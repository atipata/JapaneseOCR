import app.AppearanceManager;
import app.OcrAppFrame;
import settings.AppSettings;
import settings.SettingsStore;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // The default Swing look and feel is acceptable if the system one is unavailable.
                }

                AppSettings settings = SettingsStore.load();
                AppearanceManager.applyDefaults(settings);
                OcrAppFrame frame = new OcrAppFrame(settings);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
        });
    }
}
