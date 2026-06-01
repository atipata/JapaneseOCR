import java.io.File;

public class AppSettings {
    private String tesseractCommand;
    private String language;
    private String pageSegmentationMode;
    private File imageOutputFile;
    private File textOutputFile;
    private boolean fullScreenCapture;

    public AppSettings() {
        this.tesseractCommand = defaultTesseractCommand();
        this.language = "jpn";
        this.pageSegmentationMode = "6";
        this.imageOutputFile = new File("capture.png");
        this.textOutputFile = new File("ocr-result.txt");
        this.fullScreenCapture = false;
    }

    public AppSettings copy() {
        AppSettings copy = new AppSettings();
        copy.setTesseractCommand(tesseractCommand);
        copy.setLanguage(language);
        copy.setPageSegmentationMode(pageSegmentationMode);
        copy.setImageOutputFile(imageOutputFile);
        copy.setTextOutputFile(textOutputFile);
        copy.setFullScreenCapture(fullScreenCapture);
        return copy;
    }

    public void apply(AppSettings other) {
        setTesseractCommand(other.getTesseractCommand());
        setLanguage(other.getLanguage());
        setPageSegmentationMode(other.getPageSegmentationMode());
        setImageOutputFile(other.getImageOutputFile());
        setTextOutputFile(other.getTextOutputFile());
        setFullScreenCapture(other.isFullScreenCapture());
    }

    public String getTesseractCommand() {
        return tesseractCommand;
    }

    public void setTesseractCommand(String tesseractCommand) {
        this.tesseractCommand = trimToDefault(tesseractCommand, defaultTesseractCommand());
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = trimToDefault(language, "jpn");
    }

    public String getPageSegmentationMode() {
        return pageSegmentationMode;
    }

    public void setPageSegmentationMode(String pageSegmentationMode) {
        this.pageSegmentationMode = trimToDefault(pageSegmentationMode, "6");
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
