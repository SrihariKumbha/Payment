package ups;

import java.io.*;
import java.util.*;

public class PropertyFileTransformer {

    public static void main(String[] args) {
        // 🔧 Change these paths as needed
        String inputFolderPath = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\Email Vis\\com\\ups\\translation\\imsadmin\\CvaBeans";   // Folder with CvaBeans_*.properties
        String outputFolderPath = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\Email Vis"; // Folder where CvaJsps_*.properties will be created

        transformPropertyFiles(inputFolderPath, outputFolderPath);
    }

    public static void transformPropertyFiles(String inputFolderPath, String outputFolderPath) {
        File inputFolder = new File(inputFolderPath);
        File outputFolder = new File(outputFolderPath);

        if (!inputFolder.exists() || !inputFolder.isDirectory()) {
            System.err.println("❌ Input folder not found or not a directory: " + inputFolderPath);
            return;
        }

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
            System.out.println("📁 Created output folder: " + outputFolder.getAbsolutePath());
        }

        File[] inputFiles = inputFolder.listFiles((dir, name) -> name.startsWith("CvaBeans_") && name.endsWith(".properties"));
        if (inputFiles == null || inputFiles.length == 0) {
            System.out.println("⚠️ No matching CvaBeans_*.properties files found in " + inputFolderPath);
            return;
        }

        for (File inputFile : inputFiles) {
            try (FileInputStream fis = new FileInputStream(inputFile)) {
                Properties props = new Properties();
                props.load(fis);

                String emailValue = props.getProperty("CvaBeans_emailAddress");
                if (emailValue == null) {
                    System.out.println("⚠️ Skipping file (missing CvaBeans_emailAddress): " + inputFile.getName());
                    continue;
                }

                // Derive output file name
                String localePart = inputFile.getName().replace("CvaBeans_", "");
                File outputFile = new File(outputFolder, "CvaJsps_" + localePart);

                // Write new property file
                try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                    Properties newProps = new Properties();
                        newProps.setProperty("CvaJsps_OLIST_002_USER_SEARCHES_email", emailValue);
                    newProps.store(fos, "Generated from " + inputFile.getName());
                }

                System.out.println("✅ Created: " + outputFile.getName() + " with value: " + emailValue);

            } catch (IOException e) {
                System.err.println("❌ Error processing " + inputFile.getName() + ": " + e.getMessage());
            }
        }

        System.out.println("\n🎯 Transformation completed successfully.");
    }
}
