import java.io.*;
import java.nio.file.*;
import java.util.List;

public class Work {

    private static final String DIRECTORY_PATH = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\translations\\com\\ups\\translation\\imsadmin\\CvaMessages"; // <-- Change this
    private static final String KEY_TO_REMOVE = "CvaMessages_DUPLICATE_EMAIL_EXISTS";

    public static void main(String[] args) {
        File folder = new File(DIRECTORY_PATH);

        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("Invalid directory path: " + DIRECTORY_PATH);
            return;
        }

        /*File[] files = folder.listFiles((dir, name) -> name.matches("CvaMessages_.*\\.txt"));*/
        File [] files = folder.listFiles((dir,name)-> name.endsWith(".properties"));
        if (files == null || files.length == 0) {
            System.out.println("No matching .txt files found.");
            return;
        }

        for (File file : files) {
            try{
                /*List<String> lines = Files.readAllLines(file.toPath());
                List<String> updatedLines = lines.stream()
                        .filter(line -> !line.startsWith(KEY_TO_REMOVE))
                        .collect(Collectors.toList());
                String newFileName = file.getName().replace(".txt", ".properties");
                Path newFilePath = Paths.get(folder.getAbsolutePath(), newFileName);
                Files.write(newFilePath,updatedLines);*/

                List<String> keys= Files.readAllLines(file.toPath());
                boolean matchFound = keys.stream().anyMatch(line -> line.startsWith(KEY_TO_REMOVE + "="));
                if(!matchFound) {
                    System.out.println("not found "+file);
                }
                //code to just replace name

                /*String filepath=file.getName().replace(".txt",".prop");
                File renamedFile=new File(folder,filepath);
                file.renameTo(renamedFile);*/

        }
            catch (IOException e){
                System.out.println("IO exception "+e);
            }
    }}
}
