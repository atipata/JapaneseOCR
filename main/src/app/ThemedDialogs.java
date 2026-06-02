package app;

import settings.AppSettings;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import java.awt.Component;

public final class ThemedDialogs {
    private ThemedDialogs() {
    }

    public static void showMessage(Component parent,
                                   AppSettings settings,
                                   Object message,
                                   String title,
                                   int messageType) {
        JOptionPane optionPane = new JOptionPane(message, messageType, JOptionPane.DEFAULT_OPTION);
        JDialog dialog = optionPane.createDialog(parent, title);
        prepare(dialog, settings);
        dialog.setVisible(true);
        dialog.dispose();
    }

    public static int showConfirm(Component parent,
                                  AppSettings settings,
                                  Object message,
                                  String title,
                                  int optionType) {
        JOptionPane optionPane = new JOptionPane(message, JOptionPane.QUESTION_MESSAGE, optionType);
        JDialog dialog = optionPane.createDialog(parent, title);
        prepare(dialog, settings);
        dialog.setVisible(true);
        dialog.dispose();

        Object value = optionPane.getValue();
        if (value instanceof Integer) {
            return ((Integer) value).intValue();
        }
        return JOptionPane.CLOSED_OPTION;
    }

    private static void prepare(JDialog dialog, AppSettings settings) {
        AppearanceManager.applyToWindow(dialog, settings);
        WindowsTitleBar.apply(dialog, settings);
    }
}
