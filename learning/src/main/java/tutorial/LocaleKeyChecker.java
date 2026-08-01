package tutorial;

import java.io.*;

public class LocaleKeyChecker {
    private static final String DIRECTORY_PATH = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\duplicate\\com\\ups\\translation\\imsadmin\\CvaMessages"; // Change this
    private static final String KEY_TO_CHECK = "CvaMessages_EMAIL_EXISTS";

    public static void main(String[] args) {
        File dir = new File(DIRECTORY_PATH);
        if (!dir.isDirectory()) {
            System.out.println("Provided path is not a directory.");
            return;
        }

        File[] files = dir.listFiles((d, name) -> name.startsWith("CvaMessages_") && name.endsWith(".properties"));
        if (files == null || files.length == 0) {
            System.out.println("No matching files found.");
            return;
        }

        boolean allFilesContainKey = true;

        for (File file : files) {
            boolean keyFound = false;
            String matchedLine = null;

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith(KEY_TO_CHECK + " = ")) {
                        keyFound = true;
                        matchedLine = line;
                        break;
                    }
                }
            } catch (IOException e) {
                System.err.println("Error reading file: " + file.getName());
                e.printStackTrace();
                continue;
            }

            if (keyFound) {
                System.out.println("✅" + file.getName() + ": " + matchedLine);
            } else {
                allFilesContainKey = false;
                System.out.println("❌ Key NOT found in: " + file.getName());
            }
        }

        if (allFilesContainKey) {
            System.out.println("\n✅ Key is present in all files.");
        } else {
            System.out.println("\n❌ Key is missing in one or more files.");
        }
    }
}
