package settings;

public enum AppearancePalette {
    LIGHT("light", "Light", false),
    DARK("dark", "Dark", true),
    HIGH_CONTRAST("highContrast", "High Contrast", true);

    private final String storageCode;
    private final String displayName;
    private final boolean dark;

    AppearancePalette(String storageCode, String displayName, boolean dark) {
        this.storageCode = storageCode;
        this.displayName = displayName;
        this.dark = dark;
    }

    public String getStorageCode() {
        return storageCode;
    }

    public boolean isDark() {
        return dark;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static AppearancePalette fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return LIGHT;
        }

        if ("midnight".equalsIgnoreCase(code.trim())) {
            return DARK;
        }

        for (int index = 0; index < values().length; index++) {
            AppearancePalette palette = values()[index];
            if (palette.storageCode.equalsIgnoreCase(code.trim()) || palette.name().equalsIgnoreCase(code.trim())) {
                return palette;
            }
        }
        return LIGHT;
    }
}
