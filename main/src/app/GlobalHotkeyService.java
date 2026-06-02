package app;

import settings.AppSettings;
import settings.ShortcutParser;
import util.AppPaths;

import javax.swing.KeyStroke;
import java.awt.EventQueue;
import java.awt.event.InputEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class GlobalHotkeyService {
    private Process process;
    private Thread listenerThread;

    public synchronized void restart(AppSettings settings, Runnable callback, StatusSink statusSink) {
        stop();
        if (!settings.isGlobalCaptureShortcutEnabled()) {
            statusSink.status("Global capture shortcut disabled.");
            return;
        }

        File scriptFile = AppPaths.applicationFile(GlobalHotkeyService.class, "global-hotkey-listener.ps1").getAbsoluteFile();
        if (!scriptFile.isFile()) {
            statusSink.status("Global shortcut helper not found: " + scriptFile.getAbsolutePath());
            return;
        }

        stopExistingHelperProcesses(scriptFile);

        KeyStroke keyStroke = ShortcutParser.parse(settings.getGlobalCaptureShortcut());
        if (keyStroke == null) {
            statusSink.status("Invalid global capture shortcut: " + settings.getGlobalCaptureShortcut());
            return;
        }

        String shortcutText = ShortcutParser.format(keyStroke);
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-File",
                    scriptFile.getAbsolutePath(),
                    "-Modifiers",
                    Integer.toString(toWindowsModifiers(keyStroke.getModifiers())),
                    "-KeyCode",
                    Integer.toString(keyStroke.getKeyCode()),
                    "-Id",
                    "1979",
                    "-ParentPid",
                    Long.toString(ProcessHandle.current().pid()));
            processBuilder.redirectErrorStream(true);
            process = processBuilder.start();
            listenerThread = new Thread(new Listener(process, callback, statusSink, shortcutText), "global-hotkey-listener");
            listenerThread.setDaemon(true);
            listenerThread.start();
        } catch (IOException exception) {
            statusSink.status("Could not start global shortcut helper: " + exception.getMessage());
        }
    }

    public synchronized void stop() {
        if (process != null) {
            Process oldProcess = process;
            oldProcess.destroy();
            try {
                if (!oldProcess.waitFor(800, TimeUnit.MILLISECONDS)) {
                    oldProcess.destroyForcibly();
                    oldProcess.waitFor(800, TimeUnit.MILLISECONDS);
                }
            } catch (InterruptedException exception) {
                oldProcess.destroyForcibly();
                Thread.currentThread().interrupt();
            }
            process = null;
        }
        listenerThread = null;
    }

    private void stopExistingHelperProcesses(File scriptFile) {
        String scriptPath = scriptFile.getAbsolutePath().toLowerCase(Locale.ENGLISH);
        String scriptDirectory = scriptFile.getParentFile().getAbsolutePath().toLowerCase(Locale.ENGLISH);
        long currentProcessId = ProcessHandle.current().pid();
        ProcessHandle.allProcesses()
                .filter(processHandle -> processHandle.pid() != currentProcessId)
                .filter(processHandle -> isSameHelperProcess(processHandle, scriptPath, scriptDirectory))
                .forEach(this::stopProcess);
    }

    private boolean isSameHelperProcess(ProcessHandle processHandle, String scriptPath, String scriptDirectory) {
        Optional<String> commandLine = processHandle.info().commandLine();
        if (!commandLine.isPresent()) {
            return false;
        }

        String normalizedCommand = commandLine.get().toLowerCase(Locale.ENGLISH);
        return normalizedCommand.contains("global-hotkey-listener.ps1")
                && (normalizedCommand.contains(scriptPath) || normalizedCommand.contains(scriptDirectory));
    }

    private void stopProcess(ProcessHandle processHandle) {
        processHandle.destroy();
        try {
            processHandle.onExit().get(1500, TimeUnit.MILLISECONDS);
        } catch (Exception ignored) {
            processHandle.destroyForcibly();
        }
    }

    private int toWindowsModifiers(int javaModifiers) {
        int modifiers = 0;
        if ((javaModifiers & InputEvent.ALT_DOWN_MASK) != 0) {
            modifiers |= 0x0001;
        }
        if ((javaModifiers & InputEvent.CTRL_DOWN_MASK) != 0) {
            modifiers |= 0x0002;
        }
        if ((javaModifiers & InputEvent.SHIFT_DOWN_MASK) != 0) {
            modifiers |= 0x0004;
        }
        if ((javaModifiers & InputEvent.META_DOWN_MASK) != 0) {
            modifiers |= 0x0008;
        }
        return modifiers;
    }

    public interface StatusSink {
        void status(String message);
    }

    private static class Listener implements Runnable {
        private final Process process;
        private final Runnable callback;
        private final StatusSink statusSink;
        private final String shortcutText;

        private Listener(Process process, Runnable callback, StatusSink statusSink, String shortcutText) {
            this.process = process;
            this.callback = callback;
            this.statusSink = statusSink;
            this.shortcutText = shortcutText;
        }

        @Override
        public void run() {
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    handleLine(line);
                }
            } catch (IOException exception) {
                statusSink.status("Global shortcut helper stopped: " + exception.getMessage());
            } finally {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Nothing useful to do while closing helper output.
                }
            }
        }

        private void handleLine(final String line) {
            if ("TRIGGERED".equals(line)) {
                EventQueue.invokeLater(callback);
            } else if ("READY".equals(line)) {
                sendStatus("Global capture shortcut ready: " + shortcutText + ".");
            } else if (line != null && !line.trim().isEmpty()) {
                sendStatus(friendlyStatus(line));
            }
        }

        private String friendlyStatus(String line) {
            String lowerLine = line.toLowerCase(Locale.ENGLISH);
            if (lowerLine.contains("already registered")) {
                return "Global shortcut " + shortcutText
                        + " is already registered by another app. Choose a different global capture shortcut in Settings.";
            }
            return line;
        }

        private void sendStatus(final String message) {
            EventQueue.invokeLater(new Runnable() {
                @Override
                public void run() {
                    statusSink.status(message);
                }
            });
        }
    }
}
