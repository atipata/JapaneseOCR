package settings;

import util.FileUtil;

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
            settings.setLanguageCode(properties.getProperty("language"));
            settings.setOcrDirectionCode(properties.getProperty("ocrDirection"));
            settings.setHorizontalPageSegmentationMode(properties.getProperty("horizontalPageSegmentationMode",
                    properties.getProperty("pageSegmentationMode", "6")));
            settings.setVerticalPageSegmentationMode(properties.getProperty("verticalPageSegmentationMode", "5"));
            settings.setImageOutputFile(new File(properties.getProperty("imageOutputFile", "capture.png")));
            settings.setTextOutputFile(new File(properties.getProperty("textOutputFile", "ocr-result.txt")));
            settings.setFullScreenCapture(Boolean.parseBoolean(properties.getProperty("fullScreenCapture", "false")));
            settings.setCaptureScaleCode(properties.getProperty("captureScale", "LARGE"));
            settings.setCaptureDelayMillis(properties.getProperty("captureDelayMillis", "250"));
            settings.setAppendCaptures(Boolean.parseBoolean(properties.getProperty("appendCaptures", "true")));
            settings.setAddCaptureHeader(Boolean.parseBoolean(properties.getProperty("addCaptureHeader", "true")));
            settings.setAutoSaveAfterCapture(Boolean.parseBoolean(properties.getProperty("autoSaveAfterCapture", "true")));
            settings.setAutoCopyAfterCapture(Boolean.parseBoolean(properties.getProperty("autoCopyAfterCapture", "false")));
            settings.setCaptureShortcut(properties.getProperty("captureShortcut", "Ctrl+S"));
            settings.setSaveShortcut(properties.getProperty("saveShortcut", "Ctrl+Enter"));
            settings.setSaveAsShortcut(properties.getProperty("saveAsShortcut", "Ctrl+Shift+S"));
            settings.setDeleteLineShortcut(properties.getProperty("deleteLineShortcut", "Delete"));
            settings.setCopyLineShortcut(properties.getProperty("copyLineShortcut", "Ctrl+Shift+C"));
            settings.setCopyAllShortcut(properties.getProperty("copyAllShortcut", "Ctrl+Alt+C"));
            settings.setUndoShortcut(properties.getProperty("undoShortcut", "Ctrl+Z"));
            settings.setRedoShortcut(properties.getProperty("redoShortcut", "Ctrl+Y"));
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
        properties.setProperty("language", settings.getLanguage().getStorageCode());
        properties.setProperty("ocrDirection", settings.getOcrDirection().getCode());
        properties.setProperty("horizontalPageSegmentationMode", settings.getHorizontalPageSegmentationMode());
        properties.setProperty("verticalPageSegmentationMode", settings.getVerticalPageSegmentationMode());
        properties.setProperty("imageOutputFile", settings.getImageOutputFile().getPath());
        properties.setProperty("textOutputFile", settings.getTextOutputFile().getPath());
        properties.setProperty("fullScreenCapture", Boolean.toString(settings.isFullScreenCapture()));
        properties.setProperty("captureScale", settings.getCaptureScale().getStorageCode());
        properties.setProperty("captureDelayMillis", Integer.toString(settings.getCaptureDelayMillis()));
        properties.setProperty("appendCaptures", Boolean.toString(settings.isAppendCaptures()));
        properties.setProperty("addCaptureHeader", Boolean.toString(settings.isAddCaptureHeader()));
        properties.setProperty("autoSaveAfterCapture", Boolean.toString(settings.isAutoSaveAfterCapture()));
        properties.setProperty("autoCopyAfterCapture", Boolean.toString(settings.isAutoCopyAfterCapture()));
        properties.setProperty("captureShortcut", settings.getCaptureShortcut());
        properties.setProperty("saveShortcut", settings.getSaveShortcut());
        properties.setProperty("saveAsShortcut", settings.getSaveAsShortcut());
        properties.setProperty("deleteLineShortcut", settings.getDeleteLineShortcut());
        properties.setProperty("copyLineShortcut", settings.getCopyLineShortcut());
        properties.setProperty("copyAllShortcut", settings.getCopyAllShortcut());
        properties.setProperty("undoShortcut", settings.getUndoShortcut());
        properties.setProperty("redoShortcut", settings.getRedoShortcut());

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
