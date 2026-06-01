import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class SettingsStore {
    private static final File SETTINGS_FILE = new File("ocr-settings.properties");

    public static AppSettings load() {
        AppSettings settings = new AppSettings();
        if (!SETTINGS_FILE.isFile()) {
            return settings;
        }

        Properties properties = new Properties();
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(SETTINGS_FILE);
            properties.load(inputStream);
            settings.setTesseractCommand(properties.getProperty("tesseractCommand"));
            settings.setLanguage(properties.getProperty("language"));
            settings.setPageSegmentationMode(properties.getProperty("pageSegmentationMode"));
            settings.setImageOutputFile(new File(properties.getProperty("imageOutputFile", "capture.png")));
            settings.setTextOutputFile(new File(properties.getProperty("textOutputFile", "ocr-result.txt")));
            settings.setFullScreenCapture(Boolean.parseBoolean(properties.getProperty("fullScreenCapture", "false")));
        } catch (IOException ignored) {
            return settings;
        } finally {
            close(inputStream);
        }
        return settings;
    }

    public static void save(AppSettings settings) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("tesseractCommand", settings.getTesseractCommand());
        properties.setProperty("language", settings.getLanguage());
        properties.setProperty("pageSegmentationMode", settings.getPageSegmentationMode());
        properties.setProperty("imageOutputFile", settings.getImageOutputFile().getPath());
        properties.setProperty("textOutputFile", settings.getTextOutputFile().getPath());
        properties.setProperty("fullScreenCapture", Boolean.toString(settings.isFullScreenCapture()));

        FileUtil.ensureParentDirectory(SETTINGS_FILE);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(SETTINGS_FILE);
            properties.store(outputStream, "Japanese OCR settings");
        } finally {
            close(outputStream);
        }
    }

    private static void close(FileInputStream inputStream) {
        if (inputStream == null) {
            return;
        }
        try {
            inputStream.close();
        } catch (IOException ignored) {
            // Nothing useful to do while closing settings.
        }
    }

    private static void close(FileOutputStream outputStream) {
        if (outputStream == null) {
            return;
        }
        try {
            outputStream.close();
        } catch (IOException ignored) {
            // Nothing useful to do while closing settings.
        }
    }
}
