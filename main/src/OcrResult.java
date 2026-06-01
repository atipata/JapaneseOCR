import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class OcrResult {
    private final String text;
    private final File imageFile;

    public OcrResult(String text, File imageFile) {
        this.text = text == null ? "" : text;
        this.imageFile = imageFile;
    }

    public String getText() {
        return text;
    }

    public File getImageFile() {
        return imageFile;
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
