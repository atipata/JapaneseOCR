package ocr;

import settings.AppSettings;
import settings.OcrDirection;
import settings.OcrLanguage;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TesseractOcrService {
    private final JapaneseTextFormatter textFormatter = new JapaneseTextFormatter();

    public OcrReadResult readText(File imageFile, AppSettings settings) throws IOException, InterruptedException {
        List<OcrProfile> profiles = buildProfiles(settings);
        List<String> errors = new ArrayList<String>();
        OcrCandidate bestCandidate = null;

        for (OcrProfile profile : profiles) {
            try {
                OcrCandidate candidate = readWithProfile(imageFile, settings, profile);
                if (bestCandidate == null || candidate.score > bestCandidate.score) {
                    bestCandidate = candidate;
                }
            } catch (IOException exception) {
                errors.add(profile.direction + ": " + exception.getMessage());
                if (settings.getOcrDirection() != OcrDirection.AUTO) {
                    throw exception;
                }
            }
        }

        if (bestCandidate == null) {
            throw new IOException(joinErrors(errors));
        }

        return new OcrReadResult(bestCandidate.text, bestCandidate.profile.direction, bestCandidate.score);
    }

    public String listLanguages(AppSettings settings) throws IOException, InterruptedException {
        List<String> command = new ArrayList<String>();
        String tesseractCommand = resolveCommand(settings);
        command.add(tesseractCommand);
        command.add("--list-langs");
        addBundledTessdataDirectory(command, tesseractCommand);

        CommandResult result = run(command);
        if (result.exitCode != 0) {
            throw new IOException(buildTesseractError(result));
        }
        return result.output.trim().isEmpty() ? result.error : result.output;
    }

    private OcrCandidate readWithProfile(File imageFile, AppSettings settings, OcrProfile profile)
            throws IOException, InterruptedException {
        CommandResult textResult = run(buildOcrCommand(imageFile, settings, profile, false));
        if (textResult.exitCode != 0) {
            throw new IOException(buildTesseractError(textResult));
        }

        double confidence = 0.0;
        CommandResult tsvResult = run(buildOcrCommand(imageFile, settings, profile, true));
        if (tsvResult.exitCode == 0) {
            confidence = averageConfidence(tsvResult.output);
        }

        String normalizedText = textFormatter.normalize(textResult.output, profile.direction);
        double score = score(normalizedText, confidence);
        return new OcrCandidate(profile, normalizedText, score);
    }

    private List<OcrProfile> buildProfiles(AppSettings settings) {
        List<OcrProfile> profiles = new ArrayList<OcrProfile>();
        OcrLanguage language = settings.getLanguage();
        OcrDirection direction = settings.getOcrDirection();

        if (direction == OcrDirection.AUTO || direction == OcrDirection.HORIZONTAL) {
            profiles.add(new OcrProfile(OcrDirection.HORIZONTAL,
                    language.getHorizontalCode(),
                    settings.getHorizontalPageSegmentationMode()));
        }
        if (direction == OcrDirection.AUTO || direction == OcrDirection.VERTICAL) {
            profiles.add(new OcrProfile(OcrDirection.VERTICAL,
                    language.getVerticalCode(),
                    settings.getVerticalPageSegmentationMode()));
        }
        return profiles;
    }

    private List<String> buildOcrCommand(File imageFile, AppSettings settings, OcrProfile profile, boolean tsv) {
        List<String> command = new ArrayList<String>();
        String tesseractCommand = resolveCommand(settings);
        command.add(tesseractCommand);
        command.add(imageFile.getAbsolutePath());
        command.add("stdout");
        addBundledTessdataDirectory(command, tesseractCommand);
        command.add("-l");
        command.add(profile.languageCode);
        command.add("--psm");
        command.add(profile.pageSegmentationMode);
        if (tsv) {
            command.add("tsv");
        }
        return command;
    }

    private String resolveCommand(AppSettings settings) {
        String command = settings.getTesseractCommand();
        if (command == null || command.trim().isEmpty()) {
            return AppSettings.defaultTesseractCommand();
        }
        return command.trim();
    }

    private void addBundledTessdataDirectory(List<String> command, String tesseractCommand) {
        File executable = new File(tesseractCommand);
        File directory = executable.getParentFile();
        if (directory == null) {
            return;
        }

        File tessdataDirectory = new File(directory, "tessdata");
        if (tessdataDirectory.isDirectory()) {
            command.add("--tessdata-dir");
            command.add(tessdataDirectory.getAbsolutePath());
        }
    }

    private CommandResult run(List<String> command) throws IOException, InterruptedException {
        Process process;
        try {
            process = new ProcessBuilder(command).start();
        } catch (IOException exception) {
            throw new IOException("Could not start Tesseract OCR. Open Settings and set the path to tesseract.exe, for example C:\\Program Files\\Tesseract-OCR\\tesseract.exe.", exception);
        }

        StreamCollector output = new StreamCollector(process.getInputStream());
        StreamCollector error = new StreamCollector(process.getErrorStream());
        Thread outputThread = new Thread(output, "tesseract-output");
        Thread errorThread = new Thread(error, "tesseract-error");

        outputThread.start();
        errorThread.start();
        int exitCode = process.waitFor();
        outputThread.join();
        errorThread.join();

        return new CommandResult(exitCode, output.getText(), error.getText());
    }

    private double averageConfidence(String tsv) {
        if (tsv == null || tsv.trim().isEmpty()) {
            return 0.0;
        }

        String[] lines = tsv.split("\\r\\n|\\n|\\r");
        double total = 0.0;
        int count = 0;
        for (int index = 1; index < lines.length; index++) {
            String[] columns = lines[index].split("\\t", -1);
            if (columns.length <= 10) {
                continue;
            }
            try {
                double confidence = Double.parseDouble(columns[10]);
                if (confidence >= 0) {
                    total += confidence;
                    count++;
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed confidence cells.
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    private double score(String text, double confidence) {
        int characters = 0;
        for (int index = 0; index < text.length(); index++) {
            if (!Character.isWhitespace(text.charAt(index))) {
                characters++;
            }
        }
        return confidence + Math.min(characters, 80) * 0.25;
    }

    private String buildTesseractError(CommandResult result) {
        String message = result.error.trim();
        if (message.isEmpty()) {
            message = result.output.trim();
        }
        if (message.isEmpty()) {
            message = "Tesseract exited with code " + result.exitCode + ".";
        }
        return message + System.lineSeparator() + "Make sure Japanese trained data is installed: jpn.traineddata or jpn_vert.traineddata.";
    }

    private String joinErrors(List<String> errors) {
        if (errors.isEmpty()) {
            return "Tesseract OCR failed.";
        }
        StringBuilder builder = new StringBuilder("Tesseract OCR failed:");
        for (String error : errors) {
            builder.append(System.lineSeparator()).append(error);
        }
        return builder.toString();
    }

    private static class OcrProfile {
        private final OcrDirection direction;
        private final String languageCode;
        private final String pageSegmentationMode;

        private OcrProfile(OcrDirection direction, String languageCode, String pageSegmentationMode) {
            this.direction = direction;
            this.languageCode = languageCode;
            this.pageSegmentationMode = pageSegmentationMode;
        }
    }

    private static class OcrCandidate {
        private final OcrProfile profile;
        private final String text;
        private final double score;

        private OcrCandidate(OcrProfile profile, String text, double score) {
            this.profile = profile;
            this.text = text;
            this.score = score;
        }
    }

    private static class CommandResult {
        private final int exitCode;
        private final String output;
        private final String error;

        private CommandResult(int exitCode, String output, String error) {
            this.exitCode = exitCode;
            this.output = output == null ? "" : output;
            this.error = error == null ? "" : error;
        }
    }

    private static class StreamCollector implements Runnable {
        private final InputStream inputStream;
        private final StringBuilder text = new StringBuilder();

        private StreamCollector(InputStream inputStream) {
            this.inputStream = inputStream;
        }

        @Override
        public void run() {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append(System.lineSeparator());
                }
            } catch (IOException exception) {
                text.append(exception.getMessage());
            } finally {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Nothing useful to do while collecting process output.
                }
            }
        }

        private String getText() {
            return text.toString();
        }
    }
}
