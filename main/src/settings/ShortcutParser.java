package settings;

import javax.swing.KeyStroke;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

public class ShortcutParser {
    public static KeyStroke parse(String shortcutText) {
        if (shortcutText == null || shortcutText.trim().isEmpty()) {
            return null;
        }

        String[] parts = shortcutText.trim().split("\\+");
        int modifiers = 0;
        String keyPart = null;

        for (int index = 0; index < parts.length; index++) {
            String part = parts[index].trim();
            if (part.isEmpty()) {
                continue;
            }

            String normalized = part.toLowerCase(Locale.ENGLISH);
            if ("ctrl".equals(normalized) || "control".equals(normalized)) {
                modifiers |= InputEvent.CTRL_DOWN_MASK;
            } else if ("shift".equals(normalized)) {
                modifiers |= InputEvent.SHIFT_DOWN_MASK;
            } else if ("alt".equals(normalized)) {
                modifiers |= InputEvent.ALT_DOWN_MASK;
            } else if ("meta".equals(normalized) || "cmd".equals(normalized) || "command".equals(normalized)) {
                modifiers |= InputEvent.META_DOWN_MASK;
            } else {
                keyPart = part;
            }
        }

        if (keyPart == null) {
            return null;
        }

        int keyCode = keyCodeFor(keyPart);
        if (keyCode == KeyEvent.VK_UNDEFINED) {
            return null;
        }

        return KeyStroke.getKeyStroke(keyCode, modifiers);
    }

    public static String normalize(String shortcutText, String fallback) {
        KeyStroke keyStroke = parse(shortcutText);
        if (keyStroke == null) {
            return fallback;
        }
        return format(keyStroke);
    }

    public static String format(KeyStroke keyStroke) {
        if (keyStroke == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        int modifiers = keyStroke.getModifiers();
        appendModifier(builder, modifiers, InputEvent.CTRL_DOWN_MASK, "Ctrl");
        appendModifier(builder, modifiers, InputEvent.SHIFT_DOWN_MASK, "Shift");
        appendModifier(builder, modifiers, InputEvent.ALT_DOWN_MASK, "Alt");
        appendModifier(builder, modifiers, InputEvent.META_DOWN_MASK, "Meta");
        if (builder.length() > 0) {
            builder.append("+");
        }
        builder.append(keyName(keyStroke.getKeyCode()));
        return builder.toString();
    }

    private static void appendModifier(StringBuilder builder, int modifiers, int mask, String label) {
        if ((modifiers & mask) == 0) {
            return;
        }
        if (builder.length() > 0) {
            builder.append("+");
        }
        builder.append(label);
    }

    private static int keyCodeFor(String keyPart) {
        String normalized = keyPart.trim().toUpperCase(Locale.ENGLISH).replace(" ", "_");
        if (normalized.length() == 1) {
            return KeyEvent.getExtendedKeyCodeForChar(normalized.charAt(0));
        }

        if ("ESC".equals(normalized)) {
            normalized = "ESCAPE";
        } else if ("DEL".equals(normalized)) {
            normalized = "DELETE";
        } else if ("RETURN".equals(normalized)) {
            normalized = "ENTER";
        }

        try {
            Field field = KeyEvent.class.getField("VK_" + normalized);
            if (Modifier.isStatic(field.getModifiers())) {
                return field.getInt(null);
            }
        } catch (Exception ignored) {
            return KeyEvent.VK_UNDEFINED;
        }
        return KeyEvent.VK_UNDEFINED;
    }

    private static String keyName(int keyCode) {
        String text = KeyEvent.getKeyText(keyCode);
        return text == null || text.trim().isEmpty() ? Integer.toString(keyCode) : text;
    }
}
