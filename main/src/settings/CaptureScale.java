package settings;

public enum CaptureScale {
    SMALL("Small (75%)", 0.75),
    NORMAL("Normal (100%)", 1.0),
    LARGE("Large (200%)", 2.0),
    EXTRA_LARGE("Extra large (300%)", 3.0);

    private final String label;
    private final double multiplier;

    CaptureScale(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public String getStorageCode() {
        return name();
    }

    public static CaptureScale fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return LARGE;
        }

        String normalized = code.trim();
        for (CaptureScale scale : values()) {
            if (scale.name().equalsIgnoreCase(normalized) || scale.label.equalsIgnoreCase(normalized)) {
                return scale;
            }
        }
        return LARGE;
    }

    @Override
    public String toString() {
        return label;
    }
}
