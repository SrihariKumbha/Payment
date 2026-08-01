import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;

public class XMLFile {
    public static void main(String[] args) {
        String xmlFilePath = "C:\\Users\\CPZ4KXL\\Documents\\QVMI.xml"; // your full XML file
        String idOutputPath = "ids.txt";
        String displayNameOutputPath = "display_names.txt";
        System.out.println((displayNameOutputPath.hashCode()%1000)/1000);

        /*try {
            // Load XML Document
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            dbFactory.setIgnoringElementContentWhitespace(true);
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(new File(xmlFilePath));
            doc.getDocumentElement().normalize();

            NodeList columnNodes = doc.getElementsByTagName("COLUMN");

            BufferedWriter idWriter = new BufferedWriter(new FileWriter(idOutputPath));
            BufferedWriter displayNameWriter = new BufferedWriter(new FileWriter(displayNameOutputPath));

            for (int i = 0; i < columnNodes.getLength(); i++) {
                Node node = columnNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element columnElement = (Element) node;
                    String displayName = columnElement.getAttribute("columnName");
                    System.out.println("displayName "+displayName);


                        displayNameWriter.write(displayName);
                        displayNameWriter.newLine();

                }
            }

            idWriter.close();
            displayNameWriter.close();

            System.out.println("✅ Done! Output written to ids.txt and display_names.txt");

        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }
}
