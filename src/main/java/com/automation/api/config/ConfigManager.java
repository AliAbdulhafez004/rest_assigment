package com.automation.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads test configuration once and exposes it everywhere.
 * Resolution order for any key: JVM system property (-Dkey=value) > config.properties > default.
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static volatile ConfigManager instance;
    private final Properties properties = new Properties();

    private ConfigManager() {
        loadProperties();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on classpath");
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, e);
        }
    }

    public String get(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        return properties.getProperty(key, defaultValue);
    }

    public String get(String key) {
        return get(key, null);
    }

    public String getBaseUrl() {
        return get("base.url");
    }

    public String getUserEmail() {
        return get("user.email");
    }

    public String getUserPassword() {
        return get("user.password");
    }

    public String getProductSearchKey() {
        return get("product.search.key", "tata");
    }

    public String getOrderCountry() {
        return get("order.country", "India");
    }
}