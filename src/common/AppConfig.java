package common;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

// On charge les valeurs depuis le fichier server.properties 
//
public class AppConfig {

    private final Properties props = new Properties();

    public AppConfig(String path) {
        try (FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
        } catch (IOException e) {
            System.err.println("[CONFIG] Fallback defaults (" + path + "): " + e.getMessage());
        }
    }

    public String getString(String key, String def) {
        return props.getProperty(key, def).trim();
    }

    public int getInt(String key, int def) {
        try {
            return Integer.parseInt(props.getProperty(key, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
