package capture;

import settings.AppSettings;

import java.awt.AWTException;
import java.awt.RenderingHints;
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
            return prepareForOcr(desktopSnapshot, settings);
        }

        Rectangle selectedRegion = ScreenRegionSelector.select(screenBounds, desktopSnapshot);
        if (selectedRegion == null || selectedRegion.width < MIN_SELECTION_SIZE || selectedRegion.height < MIN_SELECTION_SIZE) {
            return null;
        }

        Rectangle localSelection = new Rectangle(selectedRegion);
        localSelection.translate(-screenBounds.x, -screenBounds.y);

        double ocrScale = effectiveOcrScale(settings);
        if (settings.isEnlargeWholeScreenBeforeCrop() && ocrScale > 1.0) {
            BufferedImage enlargedDesktop = prepareForOcr(desktopSnapshot, settings);
            Rectangle enlargedSelection = scaleRectangle(localSelection, ocrScale, enlargedDesktop);
            BufferedImage cropped = enlargedDesktop.getSubimage(
                    enlargedSelection.x,
                    enlargedSelection.y,
                    enlargedSelection.width,
                    enlargedSelection.height);
            return copyImage(cropped);
        }

        BufferedImage cropped = desktopSnapshot.getSubimage(
                localSelection.x,
                localSelection.y,
                localSelection.width,
                localSelection.height);
        return prepareForOcr(copyImage(cropped), settings);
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

    private BufferedImage prepareForOcr(BufferedImage source, AppSettings settings) {
        return scaleImage(source, effectiveOcrScale(settings), settings.isSharpTextScaling());
    }

    private double effectiveOcrScale(AppSettings settings) {
        return Math.max(1.0, settings.getCaptureScale().getMultiplier());
    }

    private BufferedImage scaleImage(BufferedImage source, double scale, boolean sharpTextScaling) {
        if (scale == 1.0) {
            return copyImage(source);
        }

        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = scaled.createGraphics();
        try {
            Object interpolation = sharpTextScaling && scale > 1.0
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                    : RenderingHints.VALUE_INTERPOLATION_BICUBIC;
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return scaled;
    }

    private Rectangle scaleRectangle(Rectangle rectangle, double scale, BufferedImage bounds) {
        int x = Math.max(0, (int) Math.floor(rectangle.x * scale));
        int y = Math.max(0, (int) Math.floor(rectangle.y * scale));
        int width = Math.max(1, (int) Math.ceil(rectangle.width * scale));
        int height = Math.max(1, (int) Math.ceil(rectangle.height * scale));

        if (x + width > bounds.getWidth()) {
            width = Math.max(1, bounds.getWidth() - x);
        }
        if (y + height > bounds.getHeight()) {
            height = Math.max(1, bounds.getHeight() - y);
        }
        return new Rectangle(x, y, width, height);
    }
}
