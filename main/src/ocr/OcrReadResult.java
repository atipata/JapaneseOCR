package ocr;

import settings.OcrDirection;

public class OcrReadResult {
    private final String text;
    private final OcrDirection detectedDirection;
    private final double confidenceScore;

    public OcrReadResult(String text, OcrDirection detectedDirection, double confidenceScore) {
        this.text = text == null ? "" : text;
        this.detectedDirection = detectedDirection == null ? OcrDirection.HORIZONTAL : detectedDirection;
        this.confidenceScore = confidenceScore;
    }

    public String getText() {
        return text;
    }

    public OcrDirection getDetectedDirection() {
        return detectedDirection;
    }

    public String getDirectionLabel() {
        return detectedDirection.toString();
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }
}
