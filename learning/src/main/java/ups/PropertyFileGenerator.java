package ups;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public class PropertyFileGenerator {

    public static void main(String[] args) {

        // 🔧 Change this to your output directory
        String outputFolderPath = "C:\\Users\\CPZ4KXL\\Documents\\QVA\\translations";

        // ✅ Locale → translation mapping
        Map<String, String> localeToTranslation = new LinkedHashMap<>();
        localeToTranslation.put("de_AT", "E-mail-Adresse");
        localeToTranslation.put("nl_BE", "E-mailadres");
        localeToTranslation.put("fr_BE", "Adresse e-mail");
        localeToTranslation.put("bg_BG", "Имейл адрес");
        localeToTranslation.put("el_CY", "Διεύθυνση ηλεκτρονικού ταχυδρομείου");
        localeToTranslation.put("cs_CZ", "E-mailová adresa");
        localeToTranslation.put("da_DK", "E-mailadresse");
        localeToTranslation.put("et_EE", "E-posti aadress");
        localeToTranslation.put("fi_FI", "Sähköpostiosoite");
        localeToTranslation.put("fr_FR", "Adresse e-mail");
        localeToTranslation.put("de_DE", "E-Mail-Adresse");
        localeToTranslation.put("el_GR", "Διεύθυνση ηλεκτρονικού ταχυδρομείου");
        localeToTranslation.put("nl_NL", "E-mailadres");
        localeToTranslation.put("hu_HU", "E-mail-cím");
        localeToTranslation.put("it_IT", "Indirizzo e-mail");
        localeToTranslation.put("lv_LV", "E-pasta adrese");
        localeToTranslation.put("lt_LT", "El. pašto adresas");
        localeToTranslation.put("fr_LU", "Adresse e-mail");
        localeToTranslation.put("no_NO", "E-postadresse");
        localeToTranslation.put("pl_PL", "Adres e-mail");
        localeToTranslation.put("pt_PT", "Endereço de e-mail");
        localeToTranslation.put("ro_RO", "Adresă de e-mail");
        localeToTranslation.put("ru_RU", "Адрес электронной почты");
        localeToTranslation.put("sk_SK", "E-mailová adresa");
        localeToTranslation.put("si_SI", "E-poštni naslov");
        localeToTranslation.put("es_ES", "Dirección de correo electrónico");
        localeToTranslation.put("sv_SE", "E-postadress");
        localeToTranslation.put("de_CH", "E-Mail-Adresse");
        localeToTranslation.put("fr_CH", "Adresse e-mail");
        localeToTranslation.put("tr_TR", "E-posta adresi");
        localeToTranslation.put("ua_UA", "Адреса електронної пошти");
        localeToTranslation.put("ru_UA", "Адрес электронной почты");

        // English locales — same translation
        String englishTranslation = "E-mail Address";
        String[] englishLocales = {
                "en_AT", "en_BE", "en_BG", "en_HR", "en_CY", "en_CZ", "en_DK", "en_GB",
                "en_EE", "en_FI", "en_FR", "en_DE", "en_GR", "en_NL", "en_HU", "en_IS",
                "en_IE", "en_IT", "en_LV", "en_LT", "en_LU", "en_MT", "en_NO", "en_PL",
                "en_PT", "en_RO", "en_RU", "en_SK", "en_SI", "en_ES", "en_SE", "en_CH",
                "en_TR", "en_UA", "en_IE", "en_GB"
        };
        for (String loc : englishLocales) {
            localeToTranslation.put(loc, englishTranslation);
        }

        // ✅ Generate property files
        for (Map.Entry<String, String> entry : localeToTranslation.entrySet()) {
            createPropertyFile(outputFolderPath, entry.getKey(), entry.getValue());
        }

        System.out.println("✅ Property files created successfully at: " + outputFolderPath);
    }

    private static void createPropertyFile(String folderPath, String locale, String translation) {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String fileName = "CvaJsps_" + locale + ".properties";
        File file = new File(folder, fileName);

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write("OLIST_002_USER_SEARCHES_email=" + translation);
        } catch (IOException e) {
            System.err.println("❌ Failed for " + locale + ": " + e.getMessage());
        }
    }
}
