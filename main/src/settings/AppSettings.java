package settings;

import util.AppPaths;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AppSettings {
    public static final String DEFAULT_CAPTURE_SHORTCUT = "Ctrl+F";
    public static final String DEFAULT_GLOBAL_CAPTURE_SHORTCUT = "Ctrl+Shift+Alt+F";
    private static final String JAPANESE_ENGLISH_SAMPLE = "\u65e5\u672c\u8a9e\u6f22\u5b57\u304b\u306a\u30ab\u30ca English ABC abc 123";
    private static final String[] PREFERRED_FONT_FAMILIES = {
            "Yu Gothic UI",
            "Yu Gothic",
            "Meiryo",
            "MS Gothic",
            "MS PGothic",
            "Noto Sans CJK JP",
            "Noto Sans JP",
            "Source Han Sans JP",
            Font.SANS_SERIF
    };

    private AppearancePalette appearancePalette;
    private String fontFamily;
    private int appFontSize;
    private int readingFontSize;
    private OcrEngine ocrEngine;
    private String tesseractCommand;
    private String paddleOcrCommand;
    private PaddleOcrModel paddleOcrModel;
    private String paddleOcrDevice;
    private File paddleOcrConfigFile;
    private OcrLanguage language;
    private OcrDirection ocrDirection;
    private String horizontalPageSegmentationMode;
    private String verticalPageSegmentationMode;
    private File imageOutputFile;
    private File textOutputFile;
    private boolean fullScreenCapture;
    private CaptureScale captureScale;
    private int captureDelayMillis;
    private boolean enlargeWholeScreenBeforeCrop;
    private boolean sharpTextScaling;
    private boolean appendCaptures;
    private boolean addCaptureHeader;
    private boolean autoSaveAfterCapture;
    private boolean autoCopyAfterCapture;
    private boolean globalCaptureShortcutEnabled;
    private String captureShortcut;
    private String globalCaptureShortcut;
    private String saveShortcut;
    private String saveAsShortcut;
    private String deleteLineShortcut;
    private String copyLineShortcut;
    private String copyAllShortcut;
    private String undoShortcut;
    private String redoShortcut;

    public AppSettings() {
        this.appearancePalette = AppearancePalette.LIGHT;
        this.fontFamily = defaultFontFamily();
        this.appFontSize = 13;
        this.readingFontSize = 24;
        this.ocrEngine = OcrEngine.TESSERACT;
        this.tesseractCommand = defaultTesseractCommand();
        this.paddleOcrCommand = defaultPaddleOcrCommand();
        this.paddleOcrModel = PaddleOcrModel.PP_OCRV5;
        this.paddleOcrDevice = "cpu";
        this.paddleOcrConfigFile = null;
        this.language = OcrLanguage.JAPANESE;
        this.ocrDirection = OcrDirection.AUTO;
        this.horizontalPageSegmentationMode = "6";
        this.verticalPageSegmentationMode = "5";
        this.imageOutputFile = defaultImageOutputFile();
        this.textOutputFile = defaultTextOutputFile();
        this.fullScreenCapture = false;
        this.captureScale = CaptureScale.LARGE;
        this.captureDelayMillis = 250;
        this.enlargeWholeScreenBeforeCrop = false;
        this.sharpTextScaling = true;
        this.appendCaptures = true;
        this.addCaptureHeader = true;
        this.autoSaveAfterCapture = true;
        this.autoCopyAfterCapture = false;
        this.globalCaptureShortcutEnabled = true;
        this.captureShortcut = DEFAULT_CAPTURE_SHORTCUT;
        this.globalCaptureShortcut = DEFAULT_GLOBAL_CAPTURE_SHORTCUT;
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
        setAppearancePalette(other.getAppearancePalette());
        setFontFamily(other.getFontFamily());
        setAppFontSize(other.getAppFontSize());
        setReadingFontSize(other.getReadingFontSize());
        setOcrEngine(other.getOcrEngine());
        setTesseractCommand(other.getTesseractCommand());
        setPaddleOcrCommand(other.getPaddleOcrCommand());
        setPaddleOcrModel(other.getPaddleOcrModel());
        setPaddleOcrDevice(other.getPaddleOcrDevice());
        setPaddleOcrConfigFile(other.getPaddleOcrConfigFile());
        setLanguage(other.getLanguage());
        setOcrDirection(other.getOcrDirection());
        setHorizontalPageSegmentationMode(other.getHorizontalPageSegmentationMode());
        setVerticalPageSegmentationMode(other.getVerticalPageSegmentationMode());
        setImageOutputFile(other.getImageOutputFile());
        setTextOutputFile(other.getTextOutputFile());
        setFullScreenCapture(other.isFullScreenCapture());
        setCaptureScale(other.getCaptureScale());
        setCaptureDelayMillis(other.getCaptureDelayMillis());
        setEnlargeWholeScreenBeforeCrop(other.isEnlargeWholeScreenBeforeCrop());
        setSharpTextScaling(other.isSharpTextScaling());
        setAppendCaptures(other.isAppendCaptures());
        setAddCaptureHeader(other.isAddCaptureHeader());
        setAutoSaveAfterCapture(other.isAutoSaveAfterCapture());
        setAutoCopyAfterCapture(other.isAutoCopyAfterCapture());
        setGlobalCaptureShortcutEnabled(other.isGlobalCaptureShortcutEnabled());
        setCaptureShortcut(other.getCaptureShortcut());
        setGlobalCaptureShortcut(other.getGlobalCaptureShortcut());
        setSaveShortcut(other.getSaveShortcut());
        setSaveAsShortcut(other.getSaveAsShortcut());
        setDeleteLineShortcut(other.getDeleteLineShortcut());
        setCopyLineShortcut(other.getCopyLineShortcut());
        setCopyAllShortcut(other.getCopyAllShortcut());
        setUndoShortcut(other.getUndoShortcut());
        setRedoShortcut(other.getRedoShortcut());
    }

    public boolean isDarkMode() {
        return appearancePalette.isDark();
    }

    public void setDarkMode(boolean darkMode) {
        this.appearancePalette = darkMode ? AppearancePalette.DARK : AppearancePalette.LIGHT;
    }

    public AppearancePalette getAppearancePalette() {
        return appearancePalette;
    }

    public void setAppearancePalette(AppearancePalette appearancePalette) {
        this.appearancePalette = appearancePalette == null ? AppearancePalette.LIGHT : appearancePalette;
    }

    public void setAppearancePaletteCode(String code) {
        this.appearancePalette = AppearancePalette.fromCode(code);
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        String family = trimToDefault(fontFamily, defaultFontFamily());
        if (isCompatibleFontFamily(family)) {
            this.fontFamily = canonicalFontFamily(family);
        } else {
            this.fontFamily = defaultFontFamily();
        }
    }

    public int getAppFontSize() {
        return appFontSize;
    }

    public void setAppFontSize(int appFontSize) {
        this.appFontSize = clamp(appFontSize, 10, 32);
    }

    public void setAppFontSize(String appFontSize) {
        setAppFontSize(parseInt(appFontSize, 13));
    }

    public int getReadingFontSize() {
        return readingFontSize;
    }

    public void setReadingFontSize(int readingFontSize) {
        this.readingFontSize = clamp(readingFontSize, 12, 72);
    }

    public void setReadingFontSize(String readingFontSize) {
        setReadingFontSize(parseInt(readingFontSize, 24));
    }

    public OcrEngine getOcrEngine() {
        return ocrEngine;
    }

    public void setOcrEngine(OcrEngine ocrEngine) {
        this.ocrEngine = ocrEngine == null ? OcrEngine.TESSERACT : ocrEngine;
    }

    public void setOcrEngineCode(String code) {
        setOcrEngine(OcrEngine.fromCode(code));
    }

    public String getTesseractCommand() {
        return tesseractCommand;
    }

    public void setTesseractCommand(String tesseractCommand) {
        String bundledTesseract = bundledTesseractCommand();
        if (!bundledTesseract.isEmpty()) {
            this.tesseractCommand = bundledTesseract;
            return;
        }
        if (hidesOcrPathSettings()) {
            this.tesseractCommand = defaultTesseractCommand();
            return;
        }
        this.tesseractCommand = usableCommandOrDefault(tesseractCommand, defaultTesseractCommand());
    }

    public String getPaddleOcrCommand() {
        return paddleOcrCommand;
    }

    public void setPaddleOcrCommand(String paddleOcrCommand) {
        String bundledPaddleOcr = bundledPaddleOcrCommand();
        if (!bundledPaddleOcr.isEmpty()) {
            this.paddleOcrCommand = bundledPaddleOcr;
            return;
        }
        if (hidesOcrPathSettings()) {
            this.paddleOcrCommand = defaultPaddleOcrCommand();
            return;
        }
        this.paddleOcrCommand = trimToDefault(paddleOcrCommand, defaultPaddleOcrCommand());
    }

    public PaddleOcrModel getPaddleOcrModel() {
        return paddleOcrModel;
    }

    public void setPaddleOcrModel(PaddleOcrModel paddleOcrModel) {
        this.paddleOcrModel = paddleOcrModel == null ? PaddleOcrModel.PP_OCRV5 : paddleOcrModel;
    }

    public void setPaddleOcrModelCode(String code) {
        this.paddleOcrModel = PaddleOcrModel.fromCode(code);
    }

    public String getPaddleOcrDevice() {
        return paddleOcrDevice;
    }

    public void setPaddleOcrDevice(String paddleOcrDevice) {
        this.paddleOcrDevice = trimToDefault(paddleOcrDevice, "cpu");
    }

    public File getPaddleOcrConfigFile() {
        return paddleOcrConfigFile;
    }

    public String getPaddleOcrConfigPath() {
        return paddleOcrConfigFile == null ? "" : paddleOcrConfigFile.getPath();
    }

    public void setPaddleOcrConfigFile(File paddleOcrConfigFile) {
        if (hidesOcrPathSettings()) {
            this.paddleOcrConfigFile = null;
            return;
        }
        if (paddleOcrConfigFile == null || paddleOcrConfigFile.getPath().trim().isEmpty()) {
            this.paddleOcrConfigFile = null;
        } else {
            this.paddleOcrConfigFile = paddleOcrConfigFile;
        }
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
        this.imageOutputFile = imageOutputFile == null ? defaultImageOutputFile() : imageOutputFile;
    }

    public File getTextOutputFile() {
        return textOutputFile;
    }

    public void setTextOutputFile(File textOutputFile) {
        this.textOutputFile = textOutputFile == null ? defaultTextOutputFile() : textOutputFile;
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

    public boolean isEnlargeWholeScreenBeforeCrop() {
        return enlargeWholeScreenBeforeCrop;
    }

    public void setEnlargeWholeScreenBeforeCrop(boolean enlargeWholeScreenBeforeCrop) {
        this.enlargeWholeScreenBeforeCrop = enlargeWholeScreenBeforeCrop;
    }

    public boolean isSharpTextScaling() {
        return sharpTextScaling;
    }

    public void setSharpTextScaling(boolean sharpTextScaling) {
        this.sharpTextScaling = sharpTextScaling;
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

    public boolean isGlobalCaptureShortcutEnabled() {
        return globalCaptureShortcutEnabled;
    }

    public void setGlobalCaptureShortcutEnabled(boolean globalCaptureShortcutEnabled) {
        this.globalCaptureShortcutEnabled = globalCaptureShortcutEnabled;
    }

    public String getCaptureShortcut() {
        return captureShortcut;
    }

    public void setCaptureShortcut(String captureShortcut) {
        this.captureShortcut = trimToDefault(captureShortcut, DEFAULT_CAPTURE_SHORTCUT);
    }

    public String getGlobalCaptureShortcut() {
        return globalCaptureShortcut;
    }

    public void setGlobalCaptureShortcut(String globalCaptureShortcut) {
        this.globalCaptureShortcut = trimToDefault(globalCaptureShortcut, DEFAULT_GLOBAL_CAPTURE_SHORTCUT);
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
        String bundledTesseract = bundledTesseractCommand();
        if (!bundledTesseract.isEmpty()) {
            return bundledTesseract;
        }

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

    public static boolean hasBundledTesseract() {
        return !bundledTesseractCommand().isEmpty();
    }

    public static boolean hidesOcrPathSettings() {
        return Boolean.parseBoolean(System.getProperty("japaneseocr.hideOcrPathSettings", "false"));
    }

    public static String bundledTesseractCommand() {
        File bundledTesseract = AppPaths.applicationFile(AppSettings.class, "tesseract\\tesseract.exe");
        return bundledTesseract.isFile() ? bundledTesseract.getAbsolutePath() : "";
    }

    public static boolean hasBundledPaddleOcr() {
        return !bundledPaddleOcrCommand().isEmpty();
    }

    public static File bundledPaddleOcrDirectory() {
        return AppPaths.applicationFile(AppSettings.class, "paddleocr\\python.exe").getParentFile();
    }

    public static File bundledPaddleOcrLauncherFile() {
        File directory = bundledPaddleOcrDirectory();
        return directory == null ? new File("") : new File(directory, "paddleocr_cli.py");
    }

    public static File bundledPaddleXCacheDirectory() {
        File directory = bundledPaddleOcrDirectory();
        return directory == null ? new File("") : new File(new File(directory, "cache"), "paddlex");
    }

    public static String bundledPaddleOcrCommand() {
        File bundledPython = AppPaths.applicationFile(AppSettings.class, "paddleocr\\python.exe");
        File bundledLauncher = bundledPaddleOcrLauncherFile();
        return bundledPython.isFile() && bundledLauncher.isFile() ? bundledPython.getAbsolutePath() : "";
    }

    public static String defaultPaddleOcrCommand() {
        String bundledPaddleOcr = bundledPaddleOcrCommand();
        if (!bundledPaddleOcr.isEmpty()) {
            return bundledPaddleOcr;
        }

        String environmentCommand = System.getenv("PADDLEOCR_CMD");
        if (environmentCommand != null && !environmentCommand.trim().isEmpty()) {
            return environmentCommand.trim();
        }
        return "paddleocr";
    }

    private static File defaultImageOutputFile() {
        return AppPaths.userDataFile("capture.png");
    }

    private static File defaultTextOutputFile() {
        return AppPaths.userDataFile("ocr-result.txt");
    }

    public static String defaultFontFamily() {
        for (int index = 0; index < PREFERRED_FONT_FAMILIES.length; index++) {
            String family = PREFERRED_FONT_FAMILIES[index];
            if (isCompatibleFontFamily(family)) {
                return canonicalFontFamily(family);
            }
        }

        String[] families = compatibleFontFamilies();
        if (families.length > 0) {
            return families[0];
        }
        return Font.SANS_SERIF;
    }

    public static String[] compatibleFontFamilies() {
        String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        List<String> compatibleFamilies = new ArrayList<String>();
        for (int index = 0; index < families.length; index++) {
            if (isCompatibleFontFamily(families[index])) {
                compatibleFamilies.add(families[index]);
            }
        }

        if (compatibleFamilies.isEmpty()) {
            compatibleFamilies.add(Font.SANS_SERIF);
        }
        return compatibleFamilies.toArray(new String[compatibleFamilies.size()]);
    }

    public static boolean isCompatibleFontFamily(String fontFamily) {
        String family = trimToDefault(fontFamily, "");
        if (family.isEmpty() || !isAvailableFontFamily(family)) {
            return false;
        }

        Font font = new Font(family, Font.PLAIN, 13);
        return font.canDisplayUpTo(JAPANESE_ENGLISH_SAMPLE) < 0;
    }

    private static boolean isAvailableFontFamily(String fontFamily) {
        String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (int index = 0; index < families.length; index++) {
            if (families[index].equalsIgnoreCase(fontFamily)) {
                return true;
            }
        }
        return false;
    }

    private static String canonicalFontFamily(String fontFamily) {
        String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (int index = 0; index < families.length; index++) {
            if (families[index].equalsIgnoreCase(fontFamily)) {
                return families[index];
            }
        }
        return fontFamily;
    }

    private static String trimToDefault(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }

    private static String usableCommandOrDefault(String value, String defaultValue) {
        String command = trimToDefault(value, defaultValue);
        if (looksLikeFilePath(command) && !new File(command).isFile()) {
            return defaultValue;
        }
        return command;
    }

    private static boolean looksLikeFilePath(String command) {
        return command.indexOf('\\') >= 0
                || command.indexOf('/') >= 0
                || command.toLowerCase().endsWith(".exe");
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private static int clamp(int value, int minimum, int maximum) {
        if (value < minimum) {
            return minimum;
        }
        if (value > maximum) {
            return maximum;
        }
        return value;
    }
}
