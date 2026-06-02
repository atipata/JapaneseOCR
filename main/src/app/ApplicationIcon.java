package app;

import util.AppPaths;

import javax.imageio.ImageIO;
import java.awt.Window;
import java.io.File;

public final class ApplicationIcon {
    private static final String ICON_FILE_NAME = "app-icon.png";

    private ApplicationIcon() {
    }

    public static void apply(Window window) {
        if (window == null) {
            return;
        }

        File iconFile = AppPaths.applicationFile(ApplicationIcon.class, ICON_FILE_NAME);
        if (!iconFile.isFile()) {
            return;
        }

        try {
            window.setIconImage(ImageIO.read(iconFile));
        } catch (Exception ignored) {
            // The app can run normally without a window icon.
        }
    }
}
