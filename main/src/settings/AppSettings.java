package settings;

import java.io.File;

public class AppSettings {
    private String tesseractCommand;
    private OcrLanguage language;
    private OcrDirection ocrDirection;
    private String horizontalPageSegmentationMode;
    private String verticalPageSegmentationMode;
    private File imageOutputFile;
    private File textOutputFile;
    private boolean fullScreenCapture;
    private CaptureScale captureScale;
    private int captureDelayMillis;
    private boolean appendCaptures;
    private boolean addCaptureHeader;
    private boolean autoSaveAfterCapture;
    private boolean autoCopyAfterCapture;
    private String captureShortcut;
    private String saveShortcut;
    private String saveAsShortcut;
    private String deleteLineShortcut;
    private String copyLineShortcut;
    private String copyAllShortcut;
    private String undoShortcut;
    private String redoShortcut;

    public AppSettings() {
        this.tesseractCommand = defaultTesseractCommand();
        this.language = OcrLanguage.JAPANESE;
        this.ocrDirection = OcrDirection.AUTO;
        this.horizontalPageSegmentationMode = "6";
        this.verticalPageSegmentationMode = "5";
        this.imageOutputFile = new File("capture.png");
        this.textOutputFile = new File("ocr-result.txt");
        this.fullScreenCapture = false;
        this.captureScale = CaptureScale.LARGE;
        this.captureDelayMillis = 250;
        this.appendCaptures = true;
        this.addCaptureHeader = true;
        this.autoSaveAfterCapture = true;
        this.autoCopyAfterCapture = false;
        this.captureShortcut = "Ctrl+S";
        this.saveShortcut = "Ctrl+Enter";
        this.saveAsShortcut = "Ctrl+Shift+S";
        this.deleteLineShortcut = "Delete";
        this.copyLineShortcut = "Ctrl+Shift+C";
        this.copyAllShortcut = "Ctrl+Alt+C";
        this.undoShortcut = "Ctrl+Z";
        this.redoShortcut = "Ctrl+Y";
    }

    public AppSettings copy() {
        AppSettings copy = new AppSettings();
        copy.apply(this);
        return copy;
    }

    public void apply(AppSettings other) {
        setTesseractCommand(other.getTesseractCommand());
        setLanguage(other.getLanguage());
        setOcrDirection(other.getOcrDirection());
        setHorizontalPageSegmentationMode(other.getHorizontalPageSegmentationMode());
        setVerticalPageSegmentationMode(other.getVerticalPageSegmentationMode());
        setImageOutputFile(other.getImageOutputFile());
        setTextOutputFile(other.getTextOutputFile());
        setFullScreenCapture(other.isFullScreenCapture());
        setCaptureScale(other.getCaptureScale());
        setCaptureDelayMillis(other.getCaptureDelayMillis());
        setAppendCaptures(other.isAppendCaptures());
        setAddCaptureHeader(other.isAddCaptureHeader());
        setAutoSaveAfterCapture(other.isAutoSaveAfterCapture());
        setAutoCopyAfterCapture(other.isAutoCopyAfterCapture());
        setCaptureShortcut(other.getCaptureShortcut());
        setSaveShortcut(other.getSaveShortcut());
        setSaveAsShortcut(other.getSaveAsShortcut());
        setDeleteLineShortcut(other.getDeleteLineShortcut());
        setCopyLineShortcut(other.getCopyLineShortcut());
        setCopyAllShortcut(other.getCopyAllShortcut());
        setUndoShortcut(other.getUndoShortcut());
        setRedoShortcut(other.getRedoShortcut());
    }

    public String getTesseractCommand() {
        return tesseractCommand;
    }

    public void setTesseractCommand(String tesseractCommand) {
        this.tesseractCommand = trimToDefault(tesseractCommand, defaultTesseractCommand());
    }

    public OcrLanguage getLanguage() {
        return language;
    }

    public void setLanguage(OcrLanguage language) {
        this.language = language == null ? OcrLanguage.JAPANESE : language;
    }

    public void setLanguageCode(String languageCode) {
        this.language = OcrLanguage.fromCode(languageCode);
    }

    public OcrDirection getOcrDirection() {
        return ocrDirection;
    }

    public void setOcrDirection(OcrDirection ocrDirection) {
        this.ocrDirection = ocrDirection == null ? OcrDirection.AUTO : ocrDirection;
    }

    public void setOcrDirectionCode(String code) {
        this.ocrDirection = OcrDirection.fromCode(code);
    }

    public String getHorizontalPageSegmentationMode() {
        return horizontalPageSegmentationMode;
    }

    public void setHorizontalPageSegmentationMode(String pageSegmentationMode) {
        this.horizontalPageSegmentationMode = trimToDefault(pageSegmentationMode, "6");
    }

    public String getVerticalPageSegmentationMode() {
        return verticalPageSegmentationMode;
    }

    public void setVerticalPageSegmentationMode(String pageSegmentationMode) {
        this.verticalPageSegmentationMode = trimToDefault(pageSegmentationMode, "5");
    }

    public File getImageOutputFile() {
        return imageOutputFile;
    }

    public void setImageOutputFile(File imageOutputFile) {
        this.imageOutputFile = imageOutputFile == null ? new File("capture.png") : imageOutputFile;
    }

    public File getTextOutputFile() {
        return textOutputFile;
    }

    public void setTextOutputFile(File textOutputFile) {
        this.textOutputFile = textOutputFile == null ? new File("ocr-result.txt") : textOutputFile;
    }

    public boolean isFullScreenCapture() {
        return fullScreenCapture;
    }

    public void setFullScreenCapture(boolean fullScreenCapture) {
        this.fullScreenCapture = fullScreenCapture;
    }

    public CaptureScale getCaptureScale() {
        return captureScale;
    }

    public void setCaptureScale(CaptureScale captureScale) {
        this.captureScale = captureScale == null ? CaptureScale.LARGE : captureScale;
    }

    public void setCaptureScaleCode(String code) {
        this.captureScale = CaptureScale.fromCode(code);
    }

    public int getCaptureDelayMillis() {
        return captureDelayMillis;
    }

    public void setCaptureDelayMillis(int captureDelayMillis) {
        if (captureDelayMillis < 0) {
            this.captureDelayMillis = 0;
        } else if (captureDelayMillis > 5000) {
            this.captureDelayMillis = 5000;
        } else {
            this.captureDelayMillis = captureDelayMillis;
        }
    }

    public void setCaptureDelayMillis(String captureDelayMillis) {
        try {
            setCaptureDelayMillis(Integer.parseInt(captureDelayMillis.trim()));
        } catch (Exception ignored) {
            setCaptureDelayMillis(250);
        }
    }

    public boolean isAppendCaptures() {
        return appendCaptures;
    }

    public void setAppendCaptures(boolean appendCaptures) {
        this.appendCaptures = appendCaptures;
    }

    public boolean isAddCaptureHeader() {
        return addCaptureHeader;
    }

    public void setAddCaptureHeader(boolean addCaptureHeader) {
        this.addCaptureHeader = addCaptureHeader;
    }

    public boolean isAutoSaveAfterCapture() {
        return autoSaveAfterCapture;
    }

    public void setAutoSaveAfterCapture(boolean autoSaveAfterCapture) {
        this.autoSaveAfterCapture = autoSaveAfterCapture;
    }

    public boolean isAutoCopyAfterCapture() {
        return autoCopyAfterCapture;
    }

    public void setAutoCopyAfterCapture(boolean autoCopyAfterCapture) {
        this.autoCopyAfterCapture = autoCopyAfterCapture;
    }

    public String getCaptureShortcut() {
        return captureShortcut;
    }

    public void setCaptureShortcut(String captureShortcut) {
        this.captureShortcut = trimToDefault(captureShortcut, "Ctrl+S");
    }

    public String getSaveShortcut() {
        return saveShortcut;
    }

    public void setSaveShortcut(String saveShortcut) {
        this.saveShortcut = trimToDefault(saveShortcut, "Ctrl+Enter");
    }

    public String getSaveAsShortcut() {
        return saveAsShortcut;
    }

    public void setSaveAsShortcut(String saveAsShortcut) {
        this.saveAsShortcut = trimToDefault(saveAsShortcut, "Ctrl+Shift+S");
    }

    public String getDeleteLineShortcut() {
        return deleteLineShortcut;
    }

    public void setDeleteLineShortcut(String deleteLineShortcut) {
        this.deleteLineShortcut = trimToDefault(deleteLineShortcut, "Delete");
    }

    public String getCopyLineShortcut() {
        return copyLineShortcut;
    }

    public void setCopyLineShortcut(String copyLineShortcut) {
        this.copyLineShortcut = trimToDefault(copyLineShortcut, "Ctrl+Shift+C");
    }

    public String getCopyAllShortcut() {
        return copyAllShortcut;
    }

    public void setCopyAllShortcut(String copyAllShortcut) {
        this.copyAllShortcut = trimToDefault(copyAllShortcut, "Ctrl+Alt+C");
    }

    public String getUndoShortcut() {
        return undoShortcut;
    }

    public void setUndoShortcut(String undoShortcut) {
        this.undoShortcut = trimToDefault(undoShortcut, "Ctrl+Z");
    }

    public String getRedoShortcut() {
        return redoShortcut;
    }

    public void setRedoShortcut(String redoShortcut) {
        this.redoShortcut = trimToDefault(redoShortcut, "Ctrl+Y");
    }

    public static String defaultTesseractCommand() {
        String environmentCommand = System.getenv("TESSERACT_CMD");
        if (environmentCommand != null && !environmentCommand.trim().isEmpty()) {
            return environmentCommand.trim();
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

    private static String trimToDefault(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
