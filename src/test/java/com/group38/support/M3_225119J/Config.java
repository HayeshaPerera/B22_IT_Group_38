package com.group38.support.M3_225119J;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPS.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    private static String get(String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = PROPS.getProperty(key);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static String baseUrl() {
        String alt = System.getProperty("baseUrl");
        if (alt != null && !alt.isBlank()) {
            return alt.trim();
        }
        return get("base.url", "http://localhost:8081");
    }

    public static String adminUsername() {
        return get("admin.username", "admin");
    }

    public static String adminPassword() {
        return get("admin.password", "Admin@123");
    }

    public static String clientUsername() {
        return get("client.username", "user");
    }

    public static String clientPassword() {
        return get("client.password", "User@123");
    }

    public static String browser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }
}
