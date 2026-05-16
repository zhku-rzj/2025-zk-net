import java.io.*;
import java.util.Properties;

public class ConfigManager {
    private static final String CONFIG_DIR = System.getProperty("user.home") + "/.zhkunet";
    private static final String CONFIG_FILE = CONFIG_DIR + "/config.properties";
    private static final int DEFAULT_INTERVAL_MS = 4000;

    public static void saveCredentials(String username, String password) throws IOException {
        saveCredentials(username, password, DEFAULT_INTERVAL_MS);
    }

    public static void saveCredentials(String username, String password, int intervalMs) throws IOException {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        Properties props = new Properties();
        props.setProperty("username", username);
        props.setProperty("password", password);
        props.setProperty("intervalMs", String.valueOf(intervalMs));
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            props.store(out, "Campus Network Auto Login Config");
        }
    }

    public static String[] loadCredentials() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            return null;
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
            String username = props.getProperty("username", "");
            String password = props.getProperty("password", "");
            if (username.isEmpty() || password.isEmpty()) {
                return null;
            }
            return new String[]{username, password};
        } catch (IOException e) {
            return null;
        }
    }

    public static int loadInterval() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            return DEFAULT_INTERVAL_MS;
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
            String val = props.getProperty("intervalMs");
            if (val != null) {
                return Integer.parseInt(val);
            }
        } catch (Exception e) {
            // 使用默认值
        }
        return DEFAULT_INTERVAL_MS;
    }
}