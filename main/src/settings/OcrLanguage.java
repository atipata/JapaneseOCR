package settings;

public enum OcrLanguage {
    JAPANESE("Japanese", "jpn", "jpn_vert"),
    JAPANESE_ENGLISH("Japanese + English", "jpn+eng", "jpn_vert+eng"),
    ENGLISH("English", "eng", "eng");

    private final String label;
    private final String horizontalCode;
    private final String verticalCode;

    OcrLanguage(String label, String horizontalCode, String verticalCode) {
        this.label = label;
        this.horizontalCode = horizontalCode;
        this.verticalCode = verticalCode;
    }

    public String getHorizontalCode() {
        return horizontalCode;
    }

    public String getVerticalCode() {
        return verticalCode;
    }

    public String getStorageCode() {
        return name();
    }

    public static OcrLanguage fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return JAPANESE;
        }

        String normalized = code.trim();
        for (OcrLanguage language : values()) {
            if (language.name().equalsIgnoreCase(normalized)
                    || language.horizontalCode.equalsIgnoreCase(normalized)
                    || language.verticalCode.equalsIgnoreCase(normalized)
                    || language.label.equalsIgnoreCase(normalized)) {
                return language;
            }
        }
        return JAPANESE;
    }

    @Override
    public String toString() {
        return label;
    }
}
