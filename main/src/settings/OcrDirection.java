package settings;

public enum OcrDirection {
    AUTO("Auto detect", "auto"),
    HORIZONTAL("Horizontal", "horizontal"),
    VERTICAL("Vertical", "vertical");

    private final String label;
    private final String code;

    OcrDirection(String label, String code) {
        this.label = label;
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static OcrDirection fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return AUTO;
        }

        String normalized = code.trim();
        for (OcrDirection direction : values()) {
            if (direction.name().equalsIgnoreCase(normalized)
                    || direction.code.equalsIgnoreCase(normalized)
                    || direction.label.equalsIgnoreCase(normalized)) {
                return direction;
            }
        }
        return AUTO;
    }

    @Override
    public String toString() {
        return label;
    }
}
