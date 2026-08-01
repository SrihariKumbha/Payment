package Analogy;


import java.io.*;
import java.util.*;

public class Test {

    private static final String KEY = "CvaJsps_OLIST_002_USER_SEARCHES_email";

    private static final Map<String, String> localeMap = new HashMap<>();

    static {
        localeMap.put("bg_BG", "Имейл адрес");
        localeMap.put("cs_CZ", "E-mailová adresa");
        localeMap.put("da_DK", "E-mailadresse");
        localeMap.put("de_DE", "E-Mail-Adresse");
        localeMap.put("el_GR", "Διεύθυνση ηλεκτρονικού ταχυδρομείου");
        localeMap.put("en_GB", "Email Address");
        localeMap.put("en_CA", "Email Address");
        localeMap.put("es_US", "Dirección de correo electrónico");
        localeMap.put("es_PR", "Dirección de correo electrónico");
        localeMap.put("es_MX", "Dirección de correo electrónico");
        localeMap.put("es_ES", "Dirección de correo electrónico");
        localeMap.put("es_AR", "Dirección de correo electrónico");
        localeMap.put("et_EE", "E-posti aadress");
        localeMap.put("fr_FR", "Adresse électronique");
        localeMap.put("fr_CA", "Adresse de courriel");
        localeMap.put("he_IL", "כתובת אימייל");
        localeMap.put("hu_HU", "E-mail cím");
        localeMap.put("it_IT", "Indirizzo E-mail");
        localeMap.put("ja_JP", "Eメール・アドレス");
        localeMap.put("ko_KR", "전자우편 주소");
        localeMap.put("lv_LV", "E-pasta adrese");
        localeMap.put("nl_NL", "E-mailadres");
        localeMap.put("pt_PT", "Endereço de e-mail");
        localeMap.put("pt_BR", "Endereço de e-mail");
        localeMap.put("ro_RO", "Adresă de e-mail");
        localeMap.put("ru_RU", "Адрес электронной почты");
        localeMap.put("sk_SK", "E-mailová adresa");
        localeMap.put("sv_SE", "E-postadress");
        localeMap.put("tr_TR", "E-posta Adresi");
        localeMap.put("vi_VN", "Địa chỉ E-mail");
        localeMap.put("zh_TW", "電子郵件地址");
        localeMap.put("zh_HK", "電子郵件地址");
        localeMap.put("zh_CN", "电子邮件地址");
    }

    public static void main(String[] args) throws Exception {

        File folder = new File("C:\\Users\\CPZ4KXL\\Documents\\QVA\\Email dropdown 2026\\Email dropdown content");

        for (File file : folder.listFiles()) {
            if (!file.getName().endsWith(".properties")) continue;

            String locale = file.getName()
                    .replace("CvaJsps_", "")
                    .replace(".properties", "");

            if (!localeMap.containsKey(locale)) continue;

            Properties props = new Properties();
            System.out.println("Processing: " + file.getName());
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(new InputStreamReader(fis, "UTF-8"));
            }

            props.setProperty(KEY, localeMap.get(locale));

            try (FileOutputStream fos = new FileOutputStream(file)) {
                props.store(new OutputStreamWriter(fos, "UTF-8"), null);
            }

            System.out.println("Updated: " + file.getName());
        }
    }
}