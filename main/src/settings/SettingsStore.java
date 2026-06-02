package settings;

import util.FileUtil;
import util.AppPaths;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class SettingsStore {
    private static final String SETTINGS_FILE_NAME = "ocr-settings.properties";
    private static final File LEGACY_SETTINGS_FILE = new File(SETTINGS_FILE_NAME);

    public static AppSettings load() {
        AppSettings settings = new AppSettings();
        File settingsFile = loadFile();
        if (!settingsFile.isFile()) {
            return settings;
        }

        Properties properties = new Properties();
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(settingsFile);
            properties.load(inputStream);
            if (properties.containsKey("appearancePalette")) {
                settings.setAppearancePaletteCode(properties.getProperty("appearancePalette"));
            } else {
                settings.setDarkMode(Boolean.parseBoolean(properties.getProperty("darkMode", "false")));
            }
            settings.setFontFamily(properties.getProperty("fontFamily"));
            settings.setAppFontSize(properties.getProperty("appFontSize", "13"));
            settings.setReadingFontSize(properties.getProperty("readingFontSize", "24"));
            settings.setOcrEngineCode(properties.getProperty("ocrEngine"));
            settings.setTesseractCommand(properties.getProperty("tesseractCommand"));
            settings.setPaddleOcrCommand(properties.getProperty("paddleOcrCommand"));
            settings.setPaddleOcrModelCode(properties.getProperty("paddleOcrModel"));
            settings.setPaddleOcrDevice(properties.getProperty("paddleOcrDevice"));
            settings.setPaddleOcrConfigFile(new File(properties.getProperty("paddleOcrConfigFile", "")));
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
            settings.setEnlargeWholeScreenBeforeCrop(Boolean.parseBoolean(properties.getProperty("enlargeWholeScreenBeforeCrop", "false")));
            settings.setSharpTextScaling(Boolean.parseBoolean(properties.getProperty("sharpTextScaling", "true")));
            settings.setAppendCaptures(Boolean.parseBoolean(properties.getProperty("appendCaptures", "true")));
            settings.setAddCaptureHeader(Boolean.parseBoolean(properties.getProperty("addCaptureHeader", "true")));
            settings.setAutoSaveAfterCapture(Boolean.parseBoolean(properties.getProperty("autoSaveAfterCapture", "true")));
            settings.setAutoCopyAfterCapture(Boolean.parseBoolean(properties.getProperty("autoCopyAfterCapture", "false")));
            settings.setGlobalCaptureShortcutEnabled(Boolean.parseBoolean(properties.getProperty("globalCaptureShortcutEnabled", "true")));
            settings.setCaptureShortcut(properties.getProperty("captureShortcut",
                    AppSettings.DEFAULT_CAPTURE_SHORTCUT));
            settings.setGlobalCaptureShortcut(properties.getProperty("globalCaptureShortcut",
                    AppSettings.DEFAULT_GLOBAL_CAPTURE_SHORTCUT));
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
        properties.setProperty("appearancePalette", settings.getAppearancePalette().getStorageCode());
        properties.setProperty("darkMode", Boolean.toString(settings.isDarkMode()));
        properties.setProperty("fontFamily", settings.getFontFamily());
        properties.setProperty("appFontSize", Integer.toString(settings.getAppFontSize()));
        properties.setProperty("readingFontSize", Integer.toString(settings.getReadingFontSize()));
        properties.setProperty("ocrEngine", settings.getOcrEngine().getStorageCode());
        properties.setProperty("tesseractCommand", settings.getTesseractCommand());
        properties.setProperty("paddleOcrCommand", settings.getPaddleOcrCommand());
        properties.setProperty("paddleOcrModel", settings.getPaddleOcrModel().getStorageCode());
        properties.setProperty("paddleOcrDevice", settings.getPaddleOcrDevice());
        properties.setProperty("paddleOcrConfigFile", settings.getPaddleOcrConfigPath());
        properties.setProperty("language", settings.getLanguage().getStorageCode());
        properties.setProperty("ocrDirection", settings.getOcrDirection().getCode());
        properties.setProperty("horizontalPageSegmentationMode", settings.getHorizontalPageSegmentationMode());
        properties.setProperty("verticalPageSegmentationMode", settings.getVerticalPageSegmentationMode());
        properties.setProperty("imageOutputFile", settings.getImageOutputFile().getPath());
        properties.setProperty("textOutputFile", settings.getTextOutputFile().getPath());
        properties.setProperty("fullScreenCapture", Boolean.toString(settings.isFullScreenCapture()));
        properties.setProperty("captureScale", settings.getCaptureScale().getStorageCode());
        properties.setProperty("captureDelayMillis", Integer.toString(settings.getCaptureDelayMillis()));
        properties.setProperty("enlargeWholeScreenBeforeCrop", Boolean.toString(settings.isEnlargeWholeScreenBeforeCrop()));
        properties.setProperty("sharpTextScaling", Boolean.toString(settings.isSharpTextScaling()));
        properties.setProperty("appendCaptures", Boolean.toString(settings.isAppendCaptures()));
        properties.setProperty("addCaptureHeader", Boolean.toString(settings.isAddCaptureHeader()));
        properties.setProperty("autoSaveAfterCapture", Boolean.toString(settings.isAutoSaveAfterCapture()));
        properties.setProperty("autoCopyAfterCapture", Boolean.toString(settings.isAutoCopyAfterCapture()));
        properties.setProperty("globalCaptureShortcutEnabled", Boolean.toString(settings.isGlobalCaptureShortcutEnabled()));
        properties.setProperty("captureShortcut", settings.getCaptureShortcut());
        properties.setProperty("globalCaptureShortcut", settings.getGlobalCaptureShortcut());
        properties.setProperty("saveShortcut", settings.getSaveShortcut());
        properties.setProperty("saveAsShortcut", settings.getSaveAsShortcut());
        properties.setProperty("deleteLineShortcut", settings.getDeleteLineShortcut());
        properties.setProperty("copyLineShortcut", settings.getCopyLineShortcut());
        properties.setProperty("copyAllShortcut", settings.getCopyAllShortcut());
        properties.setProperty("undoShortcut", settings.getUndoShortcut());
        properties.setProperty("redoShortcut", settings.getRedoShortcut());

        File settingsFile = AppPaths.userDataFile(SETTINGS_FILE_NAME);
        FileUtil.ensureParentDirectory(settingsFile);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(settingsFile);
            properties.store(outputStream, "Japanese OCR settings");
        } finally {
            close(outputStream);
        }
    }

    private static File loadFile() {
        File userSettingsFile = AppPaths.userDataFile(SETTINGS_FILE_NAME);
        if (userSettingsFile.isFile()) {
            return userSettingsFile;
        }
        return LEGACY_SETTINGS_FILE;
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
