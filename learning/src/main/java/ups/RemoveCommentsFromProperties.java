package ups;

import java.io.*;
import java.nio.file.*;

public class RemoveCommentsFromProperties {

    public static void main(String[] args) {
        String folderPath = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\Email Vis\\Email dropdown content"; // Folder with existing CvaJsps_*.properties

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("❌ Folder not found or not a directory: " + folderPath);
            return;
        }

        File[] propertyFiles = folder.listFiles((dir, name) -> name.startsWith("CvaJsps_") && name.endsWith(".properties"));
        if (propertyFiles == null || propertyFiles.length == 0) {
            System.out.println("⚠️ No matching CvaJsps_*.properties files found in " + folderPath);
            return;
        }

        for (File file : propertyFiles) {
            try {
                // Read all lines
                java.util.List<String> lines = Files.readAllLines(file.toPath());
                // Filter out lines starting with #
                java.util.List<String> filteredLines = lines.stream()
                        .filter(line -> !line.trim().startsWith("#"))
                        .toList();
                // Overwrite file with filtered lines
                Files.write(file.toPath(), filteredLines);
                System.out.println("✅ Cleaned: " + file.getName());
            } catch (IOException e) {
                System.err.println("❌ Error processing " + file.getName() + ": " + e.getMessage());
            }
        }

        System.out.println("\n🎯 All files cleaned successfully.");
    }
}
