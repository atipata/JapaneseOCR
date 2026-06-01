package ocr;

import settings.OcrDirection;

import java.util.ArrayList;
import java.util.List;

public class JapaneseTextFormatter {
    public String normalize(String text, OcrDirection direction) {
        String normalized = normalizeLineEndings(text);
        if (direction != OcrDirection.VERTICAL) {
            return normalized;
        }
        return verticalToHorizontal(normalized);
    }

    private String verticalToHorizontal(String text) {
        List<String> lines = nonEmptyLines(text);
        if (lines.isEmpty()) {
            return "";
        }

        int shortLines = 0;
        for (String line : lines) {
            if (line.trim().length() <= 2) {
                shortLines++;
            }
        }

        if (shortLines >= Math.max(1, (int) Math.ceil(lines.size() * 0.60))) {
            StringBuilder builder = new StringBuilder();
            for (String line : lines) {
                builder.append(removeInnerSpaces(line));
            }
            return builder.toString();
        }

        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < lines.size(); index++) {
            if (index > 0) {
                builder.append(System.lineSeparator());
            }
            builder.append(removeInnerSpaces(lines.get(index)));
        }
        return builder.toString();
    }

    private List<String> nonEmptyLines(String text) {
        List<String> lines = new ArrayList<String>();
        String[] rawLines = text.split("\\r\\n|\\n|\\r", -1);
        for (String rawLine : rawLines) {
            String trimmed = rawLine.trim();
            if (!trimmed.isEmpty()) {
                lines.add(trimmed);
            }
        }
        return lines;
    }

    private String normalizeLineEndings(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\r\n", "\n").replace("\r", "\n").replace("\n", System.lineSeparator());
    }

    private String removeInnerSpaces(String text) {
        return text.replace(" ", "").replace("\t", "");
    }
}
