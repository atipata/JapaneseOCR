package model;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

public class OcrResult {
    private final String text;
    private final File imageFile;
    private final String directionLabel;
    private final long ocrElapsedMillis;
    private final String captureInfo;

    public OcrResult(String text, File imageFile, String directionLabel) {
        this(text, imageFile, directionLabel, -1L);
    }

    public OcrResult(String text, File imageFile, String directionLabel, long ocrElapsedMillis) {
        this.text = text == null ? "" : text;
        this.imageFile = imageFile;
        this.directionLabel = directionLabel == null ? "" : directionLabel;
        this.ocrElapsedMillis = ocrElapsedMillis;
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        formatter.setCalendar(new GregorianCalendar());
        String elapsedLabel = this.ocrElapsedMillis >= 0L ? " / OCR " + this.ocrElapsedMillis + " ms" : "";
        this.captureInfo = formatter.format(new Date()) + " / " + this.directionLabel + elapsedLabel;
    }

    public String getText() {
        return text;
    }

    public File getImageFile() {
        return imageFile;
    }

    public String getDirectionLabel() {
        return directionLabel;
    }

    public long getOcrElapsedMillis() {
        return ocrElapsedMillis;
    }

    public String getCaptureInfo() {
        return captureInfo;
    }

    public List<OcrLine> getLines() {
        return toLines(text);
    }

    public static List<OcrLine> toLines(String text) {
        List<OcrLine> lines = new ArrayList<OcrLine>();
        if (text == null || text.isEmpty()) {
            return lines;
        }

        String[] rawLines = text.split("\\r\\n|\\n|\\r", -1);
        int lineNumber = 1;
        for (int index = 0; index < rawLines.length; index++) {
            if (index == rawLines.length - 1 && rawLines[index].isEmpty()) {
                continue;
            }
            lines.add(new OcrLine(lineNumber, rawLines[index]));
            lineNumber++;
        }
        return lines;
    }
}
