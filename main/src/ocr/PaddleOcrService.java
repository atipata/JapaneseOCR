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
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PaddleOcrService {
    private final JapaneseTextFormatter textFormatter = new JapaneseTextFormatter();

    public OcrReadResult readText(File imageFile, AppSettings settings) throws IOException, InterruptedException {
        CommandResult result = run(buildOcrCommand(imageFile, settings));
        if (result.exitCode != 0) {
            throw new IOException(buildPaddleError(result));
        }

        List<String> recognizedText = extractStringArray(result.output, "rec_texts");
        if (recognizedText.isEmpty()) {
            recognizedText = extractStringArray(result.error, "rec_texts");
        }
        if (recognizedText.isEmpty()) {
            throw new IOException("PaddleOCR ran, but no recognized text was found in its output."
                    + System.lineSeparator()
                    + shortOutput(result.output, result.error));
        }

        OcrDirection direction = settings.getOcrDirection() == OcrDirection.VERTICAL
                ? OcrDirection.VERTICAL
                : OcrDirection.HORIZONTAL;
        String normalizedText = textFormatter.normalize(joinLines(recognizedText), direction);
        return new OcrReadResult(normalizedText, direction, averageScore(result.output));
    }

    public String test(AppSettings settings) throws IOException, InterruptedException {
        CommandResult result = run(buildHelpCommand(settings, true));
        if (result.exitCode == 0) {
            return "PaddleOCR command is available." + System.lineSeparator()
                    + "Command: " + settings.getPaddleOcrCommand() + System.lineSeparator()
                    + "Model: " + settings.getPaddleOcrModel().getCode() + System.lineSeparator()
                    + "Device: " + settings.getPaddleOcrDevice();
        }

        CommandResult fallbackResult = run(buildHelpCommand(settings, false));
        if (fallbackResult.exitCode == 0) {
            return "PaddleOCR command is available, but this install may not support the PaddleOCR 3.x 'ocr' subcommand."
                    + System.lineSeparator()
                    + "The app uses: paddleocr ocr -i <image> ..."
                    + System.lineSeparator()
                    + "Install or upgrade PaddleOCR 3.x if capture fails.";
        }

        throw new IOException(buildPaddleError(result));
    }

    private List<String> buildOcrCommand(File imageFile, AppSettings settings) {
        List<String> command = new ArrayList<String>();
        addCommandPrefix(command, settings);
        command.add("ocr");
        command.add("-i");
        command.add(imageFile.getAbsolutePath());
        command.add("--lang");
        command.add(paddleLanguage(settings.getLanguage()));
        command.add("--ocr_version");
        command.add(settings.getPaddleOcrModel().getCode());
        command.add("--device");
        command.add(settings.getPaddleOcrDevice());
        command.add("--engine");
        command.add("paddle_dynamic");
        command.add("--enable_mkldnn");
        command.add("False");
        command.add("--use_doc_orientation_classify");
        command.add("False");
        command.add("--use_doc_unwarping");
        command.add("False");
        command.add("--use_textline_orientation");
        command.add(useTextlineOrientation(settings) ? "True" : "False");

        File configFile = settings.getPaddleOcrConfigFile();
        if (configFile != null && !configFile.getPath().trim().isEmpty()) {
            command.add("--paddlex_config");
            command.add(configFile.getPath());
        }
        return command;
    }

    private List<String> buildHelpCommand(AppSettings settings, boolean withOcrSubcommand) {
        List<String> command = new ArrayList<String>();
        addCommandPrefix(command, settings);
        if (withOcrSubcommand) {
            command.add("ocr");
        }
        command.add("--help");
        return command;
    }

    private void addCommandPrefix(List<String> command, AppSettings settings) {
        if (AppSettings.hasBundledPaddleOcr()) {
            command.add(AppSettings.bundledPaddleOcrCommand());
            command.add(AppSettings.bundledPaddleOcrLauncherFile().getAbsolutePath());
            return;
        }
        command.add(resolveCommand(settings));
    }

    private String resolveCommand(AppSettings settings) {
        String command = settings.getPaddleOcrCommand();
        if (command == null || command.trim().isEmpty()) {
            return AppSettings.defaultPaddleOcrCommand();
        }
        return command.trim();
    }

    private String paddleLanguage(OcrLanguage language) {
        if (language == OcrLanguage.ENGLISH) {
            return "en";
        }
        return "japan";
    }

    private boolean useTextlineOrientation(AppSettings settings) {
        return settings.getOcrDirection() == OcrDirection.AUTO || settings.getOcrDirection() == OcrDirection.VERTICAL;
    }

    private String joinLines(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(System.lineSeparator());
            }
            builder.append(line.trim());
        }
        return builder.toString();
    }

    private List<String> extractStringArray(String text, String key) {
        List<String> values = new ArrayList<String>();
        if (text == null || text.isEmpty()) {
            return values;
        }

        int searchIndex = 0;
        while (searchIndex >= 0 && searchIndex < text.length()) {
            int keyIndex = findKey(text, key, searchIndex);
            if (keyIndex < 0) {
                break;
            }

            int colonIndex = text.indexOf(':', keyIndex);
            int arrayStart = colonIndex < 0 ? -1 : text.indexOf('[', colonIndex);
            int arrayEnd = arrayStart < 0 ? -1 : matchingBracket(text, arrayStart);
            if (arrayEnd < 0) {
                break;
            }

            values.addAll(parseStrings(text.substring(arrayStart + 1, arrayEnd)));
            searchIndex = arrayEnd + 1;
        }
        return values;
    }

    private int findKey(String text, String key, int startIndex) {
        int doubleQuoted = text.indexOf("\"" + key + "\"", startIndex);
        int singleQuoted = text.indexOf("'" + key + "'", startIndex);
        if (doubleQuoted < 0) {
            return singleQuoted;
        }
        if (singleQuoted < 0) {
            return doubleQuoted;
        }
        return Math.min(doubleQuoted, singleQuoted);
    }

    private int matchingBracket(String text, int startIndex) {
        int depth = 0;
        char quote = 0;
        boolean escaped = false;
        for (int index = startIndex; index < text.length(); index++) {
            char character = text.charAt(index);
            if (quote != 0) {
                if (escaped) {
                    escaped = false;
                } else if (character == '\\') {
                    escaped = true;
                } else if (character == quote) {
                    quote = 0;
                }
                continue;
            }

            if (character == '"' || character == '\'') {
                quote = character;
            } else if (character == '[') {
                depth++;
            } else if (character == ']') {
                depth--;
                if (depth == 0) {
                    return index;
                }
            }
        }
        return -1;
    }

    private List<String> parseStrings(String text) {
        List<String> values = new ArrayList<String>();
        int index = 0;
        while (index < text.length()) {
            char quote = text.charAt(index);
            if (quote != '"' && quote != '\'') {
                index++;
                continue;
            }

            ParseResult result = parseString(text, index + 1, quote);
            values.add(result.text);
            index = result.endIndex + 1;
        }
        return values;
    }

    private ParseResult parseString(String text, int startIndex, char quote) {
        StringBuilder builder = new StringBuilder();
        int index = startIndex;
        while (index < text.length()) {
            char character = text.charAt(index);
            if (character == quote) {
                return new ParseResult(builder.toString(), index);
            }
            if (character == '\\' && index + 1 < text.length()) {
                index++;
                builder.append(unescape(text, index));
                if (text.charAt(index) == 'u' && index + 4 < text.length()) {
                    index += 4;
                }
            } else {
                builder.append(character);
            }
            index++;
        }
        return new ParseResult(builder.toString(), text.length());
    }

    private char unescape(String text, int escapeIndex) {
        char escaped = text.charAt(escapeIndex);
        if (escaped == 'n') {
            return '\n';
        }
        if (escaped == 'r') {
            return '\r';
        }
        if (escaped == 't') {
            return '\t';
        }
        if (escaped == 'u' && escapeIndex + 4 < text.length()) {
            try {
                return (char) Integer.parseInt(text.substring(escapeIndex + 1, escapeIndex + 5), 16);
            } catch (NumberFormatException ignored) {
                return escaped;
            }
        }
        return escaped;
    }

    private double averageScore(String text) {
        List<Double> scores = extractNumberArray(text, "rec_scores");
        if (scores.isEmpty()) {
            return 0.0;
        }

        double total = 0.0;
        for (Double score : scores) {
            total += score.doubleValue();
        }
        return total / scores.size() * 100.0;
    }

    private List<Double> extractNumberArray(String text, String key) {
        List<Double> values = new ArrayList<Double>();
        if (text == null || text.isEmpty()) {
            return values;
        }

        int keyIndex = findKey(text, key, 0);
        int colonIndex = keyIndex < 0 ? -1 : text.indexOf(':', keyIndex);
        int arrayStart = colonIndex < 0 ? -1 : text.indexOf('[', colonIndex);
        int arrayEnd = arrayStart < 0 ? -1 : matchingBracket(text, arrayStart);
        if (arrayEnd < 0) {
            return values;
        }

        Pattern pattern = Pattern.compile("-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?");
        Matcher matcher = pattern.matcher(text.substring(arrayStart + 1, arrayEnd));
        while (matcher.find()) {
            try {
                values.add(Double.valueOf(matcher.group()));
            } catch (NumberFormatException ignored) {
                // Skip malformed score values.
            }
        }
        return values;
    }

    private CommandResult run(List<String> command) throws IOException, InterruptedException {
        Process process;
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            configureBundledPaddleEnvironment(processBuilder.environment());
            process = processBuilder.start();
        } catch (IOException exception) {
            throw new IOException("Could not start PaddleOCR. Install PaddleOCR or open Settings and set the PaddleOCR command, for example paddleocr.exe.", exception);
        }

        StreamCollector output = new StreamCollector(process.getInputStream());
        StreamCollector error = new StreamCollector(process.getErrorStream());
        Thread outputThread = new Thread(output, "paddleocr-output");
        Thread errorThread = new Thread(error, "paddleocr-error");

        outputThread.start();
        errorThread.start();
        int exitCode = process.waitFor();
        outputThread.join();
        errorThread.join();

        return new CommandResult(exitCode, output.getText(), error.getText());
    }

    private void configureBundledPaddleEnvironment(Map<String, String> environment) {
        if (!AppSettings.hasBundledPaddleOcr()) {
            return;
        }

        File runtimeDirectory = AppSettings.bundledPaddleOcrDirectory();
        if (runtimeDirectory == null) {
            return;
        }

        prependPath(environment, runtimeDirectory);
        prependPath(environment, new File(runtimeDirectory, "DLLs"));
        prependPath(environment, new File(new File(runtimeDirectory, "Library"), "bin"));
        prependPath(environment, new File(new File(new File(runtimeDirectory, "Lib"), "site-packages"), "paddle\\libs"));
        environment.put("PYTHONNOUSERSITE", "1");
        environment.put("PADDLE_PDX_CACHE_HOME", AppSettings.bundledPaddleXCacheDirectory().getAbsolutePath());
        environment.put("PADDLEOCR_HOME", new File(new File(runtimeDirectory, "cache"), "paddleocr").getAbsolutePath());
    }

    private void prependPath(Map<String, String> environment, File directory) {
        if (directory == null || !directory.isDirectory()) {
            return;
        }

        String pathKey = pathKey(environment);
        String existingPath = environment.get(pathKey);
        String newPath = directory.getAbsolutePath()
                + (existingPath == null || existingPath.isEmpty() ? "" : File.pathSeparator + existingPath);
        environment.put(pathKey, newPath);
    }

    private String pathKey(Map<String, String> environment) {
        for (String key : environment.keySet()) {
            if ("PATH".equalsIgnoreCase(key)) {
                return key;
            }
        }
        return "PATH";
    }

    private String buildPaddleError(CommandResult result) {
        String message = result.error.trim();
        if (message.isEmpty()) {
            message = result.output.trim();
        }
        if (message.isEmpty()) {
            message = "PaddleOCR exited with code " + result.exitCode + ".";
        }
        return message + System.lineSeparator()
                + "The app expects PaddleOCR 3.x CLI syntax: paddleocr ocr -i <image> --lang japan.";
    }

    private String shortOutput(String output, String error) {
        String text = (output == null ? "" : output.trim());
        if (text.isEmpty()) {
            text = error == null ? "" : error.trim();
        }
        if (text.length() > 1200) {
            return text.substring(0, 1200) + "...";
        }
        return text;
    }

    private static class ParseResult {
        private final String text;
        private final int endIndex;

        private ParseResult(String text, int endIndex) {
            this.text = text;
            this.endIndex = endIndex;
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
