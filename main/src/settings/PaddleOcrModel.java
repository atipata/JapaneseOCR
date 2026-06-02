package settings;

public enum PaddleOcrModel {
    PP_OCRV5("PP-OCRv5"),
    PP_OCRV4("PP-OCRv4"),
    PP_OCRV3("PP-OCRv3");

    private final String code;

    PaddleOcrModel(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public String getStorageCode() {
        return name();
    }

    public static PaddleOcrModel fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return PP_OCRV5;
        }

        String normalized = code.trim();
        for (PaddleOcrModel model : values()) {
            if (model.name().equalsIgnoreCase(normalized) || model.code.equalsIgnoreCase(normalized)) {
                return model;
            }
        }
        return PP_OCRV5;
    }

    @Override
    public String toString() {
        return code;
    }
}
