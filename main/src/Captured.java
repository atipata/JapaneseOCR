import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import java.awt.AWTException;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Captured {
    private static final String DEFAULT_LANGUAGE = "jpn";
    private static final String DEFAULT_PSM = "6";
    private static final File DEFAULT_IMAGE_FILE = new File("capture.png");
    private static final File DEFAULT_TEXT_FILE = new File("ocr-result.txt");
    private static final int MIN_SELECTION_SIZE = 5;

    public static void main(String[] args) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            printUsage();
            System.exit(2);
            return;
        }

        if (options.showHelp) {
            printUsage();
            return;
        }

        try {
            Captured captured = new Captured();
            String text = captured.captureAndReadText(options);

            writeUtf8(options.textOutputFile, text);
            System.out.println("Screenshot saved: " + options.imageOutputFile.getAbsolutePath());
            System.out.println("OCR text saved: " + options.textOutputFile.getAbsolutePath());
            System.out.println();
            System.out.println(text.trim().isEmpty() ? "(No text recognized.)" : text.trim());
        } catch (Exception exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }
    }

    public String captureAndReadText(Options options) throws Exception {
        BufferedImage capture = options.fullScreen ? captureScreen(getVirtualScreenBounds()) : ScreenRegionSelector.select();
        if (capture == null || capture.getWidth() < MIN_SELECTION_SIZE || capture.getHeight() < MIN_SELECTION_SIZE) {
            throw new IllegalStateException("No screen region was selected.");
        }

        ensureParentDirectory(options.imageOutputFile);
        ImageIO.write(capture, "png", options.imageOutputFile);
        return runTesseract(options);
    }

    private static BufferedImage captureScreen(Rectangle captureArea) throws AWTException {
        return new Robot().createScreenCapture(captureArea);
    }

    private static String runTesseract(Options options) throws IOException, InterruptedException {
        List<String> command = new ArrayList<String>();
        command.add(resolveTesseractCommand(options.tesseractCommand));
        command.add(options.imageOutputFile.getAbsolutePath());
        command.add("stdout");
        command.add("-l");
        command.add(options.language);
        command.add("--psm");
        command.add(options.pageSegmentationMode);

        Process process;
        try {
            process = new ProcessBuilder(command).start();
        } catch (IOException exception) {
            throw new IOException("Could not start Tesseract OCR. Install Tesseract, add it to PATH, or run with --tesseract \"C:\\Program Files\\Tesseract-OCR\\tesseract.exe\".", exception);
        }

        StreamCollector output = new StreamCollector(process.getInputStream());
        StreamCollector error = new StreamCollector(process.getErrorStream());
        Thread outputThread = new Thread(output, "tesseract-output");
        Thread errorThread = new Thread(error, "tesseract-error");

        outputThread.start();
        errorThread.start();
        int exitCode = process.waitFor();
        outputThread.join();
        errorThread.join();

        if (exitCode != 0) {
            String message = error.getText().trim();
            if (message.isEmpty()) {
                message = "Tesseract exited with code " + exitCode + ".";
            }
            throw new IOException(message + System.lineSeparator() + "Make sure Japanese trained data is installed: jpn.traineddata for horizontal text or jpn_vert.traineddata for vertical text.");
        }

        return output.getText();
    }

    private static String resolveTesseractCommand(String configuredCommand) {
        if (configuredCommand != null && !configuredCommand.trim().isEmpty()) {
            return configuredCommand;
        }

        String environmentCommand = System.getenv("TESSERACT_CMD");
        if (environmentCommand != null && !environmentCommand.trim().isEmpty()) {
            return environmentCommand;
        }

        File defaultWindowsPath = new File("C:\\Program Files\\Tesseract-OCR\\tesseract.exe");
        if (defaultWindowsPath.isFile()) {
            return defaultWindowsPath.getAbsolutePath();
        }

        File defaultWindowsX86Path = new File("C:\\Program Files (x86)\\Tesseract-OCR\\tesseract.exe");
        if (defaultWindowsX86Path.isFile()) {
            return defaultWindowsX86Path.getAbsolutePath();
        }

        return "tesseract";
    }

    private static Rectangle getVirtualScreenBounds() {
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

    private static void ensureParentDirectory(File file) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Could not create directory: " + parent.getAbsolutePath());
        }
    }

    private static void writeUtf8(File file, String text) throws IOException {
        ensureParentDirectory(file);
        Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        try {
            writer.write(text);
        } finally {
            writer.close();
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java Captured [options]");
        System.out.println("Options:");
        System.out.println("  --full                 Capture the full virtual screen instead of selecting a region.");
        System.out.println("  --lang <code>          Tesseract language code. Default: jpn. Use jpn_vert for vertical Japanese.");
        System.out.println("  --psm <mode>           Tesseract page segmentation mode. Default: 6.");
        System.out.println("  --image <path>         Screenshot output path. Default: capture.png.");
        System.out.println("  --text <path>          OCR text output path. Default: ocr-result.txt.");
        System.out.println("  --tesseract <path>     Path to tesseract.exe if it is not on PATH.");
    }

    public static class Options {
        private boolean fullScreen;
        private boolean showHelp;
        private String language = DEFAULT_LANGUAGE;
        private String pageSegmentationMode = DEFAULT_PSM;
        private String tesseractCommand;
        private File imageOutputFile = DEFAULT_IMAGE_FILE;
        private File textOutputFile = DEFAULT_TEXT_FILE;

        public static Options parse(String[] args) {
            Options options = new Options();
            for (int index = 0; index < args.length; index++) {
                String argument = args[index];
                if ("--full".equals(argument)) {
                    options.fullScreen = true;
                } else if ("--help".equals(argument) || "-h".equals(argument)) {
                    options.showHelp = true;
                } else if ("--lang".equals(argument)) {
                    options.language = requireValue(args, ++index, argument);
                } else if ("--psm".equals(argument)) {
                    options.pageSegmentationMode = requireValue(args, ++index, argument);
                } else if ("--image".equals(argument) || "--output".equals(argument)) {
                    options.imageOutputFile = new File(requireValue(args, ++index, argument));
                } else if ("--text".equals(argument)) {
                    options.textOutputFile = new File(requireValue(args, ++index, argument));
                } else if ("--tesseract".equals(argument)) {
                    options.tesseractCommand = requireValue(args, ++index, argument);
                } else {
                    throw new IllegalArgumentException("Unknown option: " + argument);
                }
            }
            return options;
        }

        private static String requireValue(String[] args, int index, String option) {
            if (index >= args.length || args[index].trim().isEmpty()) {
                throw new IllegalArgumentException(option + " requires a value.");
            }
            return args[index];
        }
    }

    private static class StreamCollector implements Runnable {
        private final InputStream inputStream;
        private final StringBuilder text = new StringBuilder();

        private StreamCollector(InputStream inputStream) {
            this.inputStream = inputStream;
        }

        @Override
        public void run() {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append(System.lineSeparator());
                }
            } catch (IOException exception) {
                text.append(exception.getMessage());
            } finally {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Nothing useful to do while collecting process output.
                }
            }
        }

        private String getText() {
            return text.toString();
        }
    }

    private static class ScreenRegionSelector extends JWindow {
        private final Rectangle screenBounds;
        private final BufferedImage screenImage;
        private final Object lock = new Object();
        private Point startPoint;
        private Point endPoint;
        private Rectangle selectedRegion;
        private boolean finished;

        private ScreenRegionSelector(Rectangle screenBounds, BufferedImage screenImage) {
            this.screenBounds = new Rectangle(screenBounds);
            this.screenImage = screenImage;
            setBounds(screenBounds);
            setAlwaysOnTop(true);

            SelectionPanel panel = new SelectionPanel();
            panel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            setContentPane(panel);
            installKeyBindings(panel);
            installMouseHandlers(panel);
        }

        private static BufferedImage select() throws InvocationTargetException, InterruptedException, AWTException {
            final Rectangle bounds = getVirtualScreenBounds();
            final BufferedImage desktopSnapshot = captureScreen(bounds);
            final ScreenRegionSelector[] selector = new ScreenRegionSelector[1];
            EventQueue.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    selector[0] = new ScreenRegionSelector(bounds, desktopSnapshot);
                    selector[0].setVisible(true);
                    selector[0].toFront();
                    selector[0].requestFocus();
                }
            });
            Rectangle selected = selector[0].waitForSelection();
            if (selected == null) {
                return null;
            }

            Rectangle localSelection = new Rectangle(selected);
            localSelection.translate(-bounds.x, -bounds.y);
            BufferedImage cropped = desktopSnapshot.getSubimage(localSelection.x, localSelection.y, localSelection.width, localSelection.height);
            BufferedImage copy = new BufferedImage(cropped.getWidth(), cropped.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = copy.createGraphics();
            try {
                graphics.drawImage(cropped, 0, 0, null);
            } finally {
                graphics.dispose();
            }
            return copy;
        }

        private Rectangle waitForSelection() throws InterruptedException {
            synchronized (lock) {
                while (!finished) {
                    lock.wait();
                }
                return selectedRegion == null ? null : new Rectangle(selectedRegion);
            }
        }

        private void installKeyBindings(JComponent component) {
            InputMap inputMap = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap actionMap = component.getActionMap();
            inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
            actionMap.put("cancel", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    finish(null);
                }
            });
        }

        private void installMouseHandlers(final SelectionPanel panel) {
            MouseAdapter mouseAdapter = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    if (event.isPopupTrigger()) {
                        finish(null);
                        return;
                    }
                    startPoint = event.getLocationOnScreen();
                    endPoint = startPoint;
                    updateSelection(panel);
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    endPoint = event.getLocationOnScreen();
                    updateSelection(panel);
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    if (event.isPopupTrigger()) {
                        finish(null);
                        return;
                    }
                    endPoint = event.getLocationOnScreen();
                    updateSelection(panel);
                    if (selectedRegion != null && selectedRegion.width >= MIN_SELECTION_SIZE && selectedRegion.height >= MIN_SELECTION_SIZE) {
                        finish(selectedRegion);
                    } else {
                        finish(null);
                    }
                }
            };
            panel.addMouseListener(mouseAdapter);
            panel.addMouseMotionListener(mouseAdapter);
        }

        private void updateSelection(JComponent component) {
            if (startPoint == null || endPoint == null) {
                selectedRegion = null;
            } else {
                int x = Math.min(startPoint.x, endPoint.x);
                int y = Math.min(startPoint.y, endPoint.y);
                int width = Math.abs(startPoint.x - endPoint.x);
                int height = Math.abs(startPoint.y - endPoint.y);
                selectedRegion = new Rectangle(x, y, width, height);
            }
            component.repaint();
        }

        private void finish(Rectangle region) {
            synchronized (lock) {
                selectedRegion = region == null ? null : new Rectangle(region);
                finished = true;
                dispose();
                lock.notifyAll();
            }
        }

        private class SelectionPanel extends JPanel {
            private SelectionPanel() {
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D graphics2D = (Graphics2D) graphics.create();
                try {
                    graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    graphics2D.drawImage(screenImage, 0, 0, null);
                    graphics2D.setColor(new Color(0, 0, 0, 110));
                    graphics2D.fillRect(0, 0, getWidth(), getHeight());

                    if (selectedRegion != null) {
                        Rectangle localSelection = new Rectangle(selectedRegion);
                        localSelection.translate(-screenBounds.x, -screenBounds.y);
                        graphics2D.setColor(new Color(255, 255, 255, 45));
                        graphics2D.fill(localSelection);
                        graphics2D.setColor(Color.WHITE);
                        graphics2D.setStroke(new BasicStroke(2f));
                        graphics2D.draw(localSelection);
                    }

                    graphics2D.setColor(Color.WHITE);
                    graphics2D.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
                    graphics2D.drawString("Drag to select Japanese text. Press Esc to cancel.", 24, 36);
                } finally {
                    graphics2D.dispose();
                }
            }
        }
    }
}
