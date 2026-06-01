import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TesseractOcrService {
    public String readText(File imageFile, AppSettings settings) throws IOException, InterruptedException {
        List<String> command = new ArrayList<String>();
        command.add(resolveCommand(settings));
        command.add(imageFile.getAbsolutePath());
        command.add("stdout");
        command.add("-l");
        command.add(settings.getLanguage());
        command.add("--psm");
        command.add(settings.getPageSegmentationMode());

        CommandResult result = run(command);
        if (result.exitCode != 0) {
            throw new IOException(buildTesseractError(result));
        }
        return result.output;
    }

    public String listLanguages(AppSettings settings) throws IOException, InterruptedException {
        List<String> command = new ArrayList<String>();
        command.add(resolveCommand(settings));
        command.add("--list-langs");

        CommandResult result = run(command);
        if (result.exitCode != 0) {
            throw new IOException(buildTesseractError(result));
        }
        return result.output.trim().isEmpty() ? result.error : result.output;
    }

    private String resolveCommand(AppSettings settings) {
        String command = settings.getTesseractCommand();
        if (command == null || command.trim().isEmpty()) {
            return AppSettings.defaultTesseractCommand();
        }
        return command.trim();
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
