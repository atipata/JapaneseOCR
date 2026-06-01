package model;

public class OcrLine {
    private final int number;
    private final String text;

    public OcrLine(int number, String text) {
        this.number = number;
        this.text = text == null ? "" : text;
    }

    public int getNumber() {
        return number;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return number + ". " + (text.trim().isEmpty() ? "(blank line)" : text);
    }
}
