package tutorial;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

public class Trans {

    // Define the directory containing the .txt files
    private static final String DIRECTORY_PATH = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\translations\\com\\ups\\translation\\imsadmin\\CvaMessages";

    public static void main(String[] args) {
        try {
            Files.walk(Paths.get(DIRECTORY_PATH))
                    .filter(p -> p.toString().endsWith(".properties"))
                    .forEach(Trans::updateFileKeys);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void updateFileKeys(Path filePath) {
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

            List<String> updatedLines = lines.stream()
                    .map(line -> line
                            .replaceFirst("^CvaMessages_SEARCH_USER=", "CvaMessages_SEARCH_NO_USERS=")
                            .replaceFirst("^CvaMessages_DUPLICATE_EXISTS=", "CvaMessages_DUPLICATE_EMAIL_EXISTS="))
                    .collect(Collectors.toList());

            Files.write(filePath, updatedLines, StandardCharsets.UTF_8);
            System.out.println("Updated: " + filePath);

        } catch (IOException e) {
            System.err.println("Failed to update file: " + filePath);
            e.printStackTrace();
        }
    }
}
