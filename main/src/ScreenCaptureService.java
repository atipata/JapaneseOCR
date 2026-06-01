import java.awt.AWTException;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

public class ScreenCaptureService {
    public static final int MIN_SELECTION_SIZE = 5;

    public BufferedImage capture(AppSettings settings) throws Exception {
        Rectangle screenBounds = getVirtualScreenBounds();
        BufferedImage desktopSnapshot = captureScreen(screenBounds);

        if (settings.isFullScreenCapture()) {
            return desktopSnapshot;
        }

        Rectangle selectedRegion = ScreenRegionSelector.select(screenBounds, desktopSnapshot);
        if (selectedRegion == null || selectedRegion.width < MIN_SELECTION_SIZE || selectedRegion.height < MIN_SELECTION_SIZE) {
            return null;
        }

        Rectangle localSelection = new Rectangle(selectedRegion);
        localSelection.translate(-screenBounds.x, -screenBounds.y);
        BufferedImage cropped = desktopSnapshot.getSubimage(localSelection.x, localSelection.y, localSelection.width, localSelection.height);
        return copyImage(cropped);
    }

    public static BufferedImage captureScreen(Rectangle captureArea) throws AWTException {
        return new Robot().createScreenCapture(captureArea);
    }

    public static Rectangle getVirtualScreenBounds() {
        Rectangle bounds = null;
        GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] devices = environment.getScreenDevices();
        for (GraphicsDevice device : devices) {
            GraphicsConfiguration[] configurations = device.getConfigurations();
            for (GraphicsConfiguration configuration : configurations) {
                if (bounds == null) {
                    bounds = new Rectangle(configuration.getBounds());
                } else {
                    bounds = bounds.union(configuration.getBounds());
                }
            }
        }

        if (bounds == null) {
            return new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        }
        return bounds;
    }

    private BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = copy.createGraphics();
        try {
            graphics.drawImage(source, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return copy;
    }
}
