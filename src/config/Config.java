package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Properties;

public class Config {
    private static final String CONFIG_FILE = "/config.properties";

    public static Optional<String> getApiKey() {
        Properties properties = new Properties();

        try (InputStream input = Config.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                System.out.println("No se encontró el archivo config.properties");
                return Optional.empty();
            }

            properties.load(input);
            return Optional.ofNullable(properties.getProperty("API_KEY"));

        } catch (IOException e) {
            System.out.println("Error leyendo config.properties: " + e.getMessage());
            return Optional.empty();
        }
    }

    public static Optional<String> getApikey() {
        return null;
    }
}