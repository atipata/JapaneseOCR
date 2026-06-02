package app;

import settings.AppSettings;

import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.Charset;
import java.util.Locale;

public final class WindowsTitleBar {
    private static final int DWMWA_USE_IMMERSIVE_DARK_MODE = 20;
    private static final int DWMWA_USE_IMMERSIVE_DARK_MODE_OLD = 19;
    private static final Charset UTF_16_LE = Charset.forName("UTF-16LE");

    private WindowsTitleBar() {
    }

    public static void apply(Window window, AppSettings settings) {
        if (window == null || settings == null || !window.isDisplayable() || !isWindows()) {
            return;
        }

        try {
            String title = windowTitle(window);
            if (!title.trim().isEmpty()) {
                setDarkTitleBar(title, settings.isDarkMode());
            }
        } catch (Throwable ignored) {
            // Native title bar theming is best-effort. Swing theming still works without it.
        }
    }

    private static boolean isWindows() {
        String osName = System.getProperty("os.name", "");
        return osName.toLowerCase(Locale.ENGLISH).contains("win");
    }

    private static String windowTitle(Window window) {
        if (window instanceof Frame) {
            return ((Frame) window).getTitle();
        }
        if (window instanceof Dialog) {
            return ((Dialog) window).getTitle();
        }
        return "";
    }

    private static void setDarkTitleBar(String windowTitle, boolean dark) throws Throwable {
        System.loadLibrary("user32");
        System.loadLibrary("dwmapi");

        Linker linker = Linker.nativeLinker();
        SymbolLookup symbolLookup = SymbolLookup.loaderLookup();
        MethodHandle findWindowW = linker.downcallHandle(
                symbolLookup.find("FindWindowW").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
        MethodHandle dwmSetWindowAttribute = linker.downcallHandle(
                symbolLookup.find("DwmSetWindowAttribute").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_INT,
                        ValueLayout.ADDRESS,
                        ValueLayout.JAVA_INT,
                        ValueLayout.ADDRESS,
                        ValueLayout.JAVA_INT));

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment title = arena.allocateFrom(windowTitle, UTF_16_LE);
            MemorySegment hwnd = (MemorySegment) findWindowW.invoke(MemorySegment.NULL, title);
            if (MemorySegment.NULL.equals(hwnd)) {
                return;
            }

            MemorySegment value = arena.allocate(ValueLayout.JAVA_INT);
            value.set(ValueLayout.JAVA_INT, 0, dark ? 1 : 0);
            int result = (Integer) dwmSetWindowAttribute.invoke(
                    hwnd,
                    DWMWA_USE_IMMERSIVE_DARK_MODE,
                    value,
                    Integer.valueOf(4));
            if (result != 0) {
                dwmSetWindowAttribute.invoke(
                        hwnd,
                        DWMWA_USE_IMMERSIVE_DARK_MODE_OLD,
                        value,
                        Integer.valueOf(4));
            }
        }
    }
}
