package app;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImagePreviewPanel extends JPanel {
    private BufferedImage image;

    public ImagePreviewPanel() {
        setBackground(new Color(33, 33, 33));
    }

    public void setImage(File file) throws IOException {
        if (file == null || !file.isFile()) {
            image = null;
        } else {
            image = ImageIO.read(file);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D) graphics.create();
        try {
            if (image == null) {
                drawEmptyState(graphics2D);
                return;
            }

            int padding = 20;
            int availableWidth = Math.max(1, getWidth() - padding * 2);
            int availableHeight = Math.max(1, getHeight() - padding * 2);
            double scale = Math.min(1.0, Math.min((double) availableWidth / image.getWidth(), (double) availableHeight / image.getHeight()));
            int drawWidth = Math.max(1, (int) Math.round(image.getWidth() * scale));
            int drawHeight = Math.max(1, (int) Math.round(image.getHeight() * scale));
            int x = (getWidth() - drawWidth) / 2;
            int y = (getHeight() - drawHeight) / 2;

            Object interpolation = scale < 1.0
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                    : RenderingHints.VALUE_INTERPOLATION_BILINEAR;
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
            graphics2D.drawImage(image, x, y, drawWidth, drawHeight, null);
            graphics2D.setColor(translucent(getForeground(), 90));
            graphics2D.drawRect(x, y, drawWidth, drawHeight);
        } finally {
            graphics2D.dispose();
        }
    }

    private void drawEmptyState(Graphics2D graphics2D) {
        graphics2D.setColor(getForeground());
        Font font = getFont() == null ? new Font(Font.SANS_SERIF, Font.PLAIN, 16) : getFont();
        graphics2D.setFont(font);
        String message = "No screenshot yet";
        int width = graphics2D.getFontMetrics().stringWidth(message);
        graphics2D.drawString(message, (getWidth() - width) / 2, getHeight() / 2);
    }

    private Color translucent(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
