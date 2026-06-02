package settings;

import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ShortcutField extends JTextField {
    public ShortcutField(int columns) {
        super(columns);
        setEditable(false);
        setFocusable(true);
        setToolTipText("Click here, then press the shortcut keys.");
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                captureShortcut(event);
            }

            @Override
            public void keyTyped(KeyEvent event) {
                event.consume();
            }
        });
    }

    private void captureShortcut(KeyEvent event) {
        event.consume();
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            return;
        }

        int modifiers = event.getModifiersEx();
        int keyCode = event.getKeyCode();
        if (isModifierOnly(keyCode)) {
            return;
        }

        setText(ShortcutParser.format(KeyStroke.getKeyStroke(keyCode, modifiers)));
    }

    private boolean isModifierOnly(int keyCode) {
        return keyCode == KeyEvent.VK_SHIFT
                || keyCode == KeyEvent.VK_CONTROL
                || keyCode == KeyEvent.VK_ALT
                || keyCode == KeyEvent.VK_ALT_GRAPH
                || keyCode == KeyEvent.VK_META;
    }
}
