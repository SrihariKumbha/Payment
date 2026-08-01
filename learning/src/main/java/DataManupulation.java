import java.io.*;
import java.nio.file.*;
import java.util.regex.*;

public class DataManupulation {

    private static final String TABLE_REGEX = "<table([^>]*?)>";
    private static final String ROLE_ARIA = "role=\"presentation\" aria-hidden=\"true\"";

    public static void main(String[] args) throws IOException {
        // Change this to the directory containing your JSP files
        Path jspDir = Paths.get("C:\\Users\\CPZ4KXL\\IdeaProjects\\QVAdminprepreak\\src\\main\\webapp\\cva");
        Files.walk(jspDir)
                .filter(path -> path.toString().endsWith(".jsp"))
                .forEach(DataManupulation::processFile);
    }

    private static void processFile(Path filePath) {
        try {
            String content = Files.readString(filePath);

            // Only proceed if <table is present and missing our attributes
            if (content.contains("<table") && !content.contains("role=\"presentation\"")) {
                Pattern pattern = Pattern.compile(TABLE_REGEX, Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(content);

                StringBuffer sb = new StringBuffer();
                while (matcher.find()) {
                    String tableTag = matcher.group(0);
                    System.out.println("tabletag "+tableTag);
                    String updatedTag = tableTag.replaceFirst(
                            "<table",
                            "<table role=\"presentation\" aria-hidden=\"true\""
                    );
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(updatedTag));
                }
                matcher.appendTail(sb);

                // Write the modified content back to the file
                Files.writeString(filePath, sb.toString());
                System.out.println("Updated: " + filePath);
            }
        } catch (IOException e) {
            System.err.println("Error processing file: " + filePath + "\n" + e.getMessage());
        }
    }
}
