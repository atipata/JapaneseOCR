package settings;

public enum OcrEngine {
    TESSERACT("Tesseract"),
    PADDLE_OCR("PaddleOCR");

    private final String label;

    OcrEngine(String label) {
        this.label = label;
    }

    public String getStorageCode() {
        return name();
    }

    public static OcrEngine fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return TESSERACT;
        }

        String normalized = code.trim();
        for (OcrEngine engine : values()) {
            if (engine.name().equalsIgnoreCase(normalized) || engine.label.equalsIgnoreCase(normalized)) {
                return engine;
            }
        }
        return TESSERACT;
    }

    @Override
    public String toString() {
        return label;
    }
}
