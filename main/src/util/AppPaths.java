package util;

import java.io.File;
import java.net.URI;

public final class AppPaths {
    private static final String APP_DIRECTORY_NAME = "JapaneseOCR";

    private AppPaths() {
    }

    public static File userDataDirectory() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.trim().isEmpty()) {
            return new File(appData, APP_DIRECTORY_NAME);
        }
        return new File(System.getProperty("user.home"), "." + APP_DIRECTORY_NAME.toLowerCase());
    }

    public static File userDataFile(String fileName) {
        return new File(userDataDirectory(), fileName);
    }

    public static File userOrApplicationFile(Class<?> anchorClass, String fileName) {
        File userFile = userDataFile(fileName);
        if (userFile.isFile()) {
            return userFile;
        }
        return applicationFile(anchorClass, fileName);
    }

    public static File applicationFile(Class<?> anchorClass, String fileName) {
        File workingDirectoryFile = new File(fileName).getAbsoluteFile();
        if (workingDirectoryFile.isFile()) {
            return workingDirectoryFile;
        }

        File codeDirectory = codeLocationDirectory(anchorClass);
        if (codeDirectory != null) {
            File besideCode = new File(codeDirectory, fileName);
            if (besideCode.isFile()) {
                return besideCode;
            }

            File parent = codeDirectory.getParentFile();
            if (parent != null) {
                File besideParent = new File(parent, fileName);
                if (besideParent.isFile()) {
                    return besideParent;
                }
            }
        }

        return workingDirectoryFile;
    }

    private static File codeLocationDirectory(Class<?> anchorClass) {
        try {
            URI location = anchorClass.getProtectionDomain().getCodeSource().getLocation().toURI();
            File file = new File(location);
            return file.isFile() ? file.getParentFile() : file;
        } catch (Exception ignored) {
            return null;
        }
    }
}
