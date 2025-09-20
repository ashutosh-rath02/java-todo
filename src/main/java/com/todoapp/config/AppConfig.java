package com.todoapp.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration manager for the application.
 * Loads configuration from properties files and environment variables.
 */
public class AppConfig {
    
    private static final String CONFIG_FILE = "application.properties";
    private static final Properties properties = new Properties();
    
    static {
        loadConfiguration();
    }
    
    // Server configuration
    public static int getServerPort() {
        return getIntProperty("server.port", 8080);
    }
    
    public static String getServerHost() {
        return getStringProperty("server.host", "localhost");
    }
    
    // Data configuration
    public static String getDataFile() {
        return getStringProperty("data.file", "todos.txt");
    }
    
    // CORS configuration
    public static boolean isCorsEnabled() {
        return getBooleanProperty("cors.enabled", true);
    }
    
    public static String getAllowedOrigins() {
        return getStringProperty("cors.allowed.origins", "*");
    }
    
    // Logging configuration
    public static String getLogLevel() {
        return getStringProperty("logging.level", "INFO");
    }
    
    // Cache configuration
    public static boolean isCacheEnabled() {
        return getBooleanProperty("cache.enabled", true);
    }
    
    public static int getCacheSize() {
        return getIntProperty("cache.size", 1000);
    }
    
    private static void loadConfiguration() {
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Could not load configuration file: " + e.getMessage());
        }
    }
    
    private static String getStringProperty(String key, String defaultValue) {
        // Check environment variable first
        String envValue = System.getenv(key.toUpperCase().replace(".", "_"));
        if (envValue != null) {
            return envValue;
        }
        
        // Check system property
        String sysValue = System.getProperty(key);
        if (sysValue != null) {
            return sysValue;
        }
        
        // Check properties file
        return properties.getProperty(key, defaultValue);
    }
    
    private static int getIntProperty(String key, int defaultValue) {
        String value = getStringProperty(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    private static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getStringProperty(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }
    
    // Utility method to get all properties (for debugging)
    public static Properties getAllProperties() {
        Properties allProps = new Properties();
        allProps.putAll(properties);
        
        // Add system properties
        System.getProperties().forEach((key, value) -> {
            if (key.toString().startsWith("todoapp.")) {
                allProps.setProperty(key.toString(), value.toString());
            }
        });
        
        // Add environment variables
        System.getenv().forEach((key, value) -> {
            if (key.startsWith("TODOAPP_")) {
                String propKey = key.toLowerCase().replace("_", ".");
                allProps.setProperty(propKey, value);
            }
        });
        
        return allProps;
    }
}

