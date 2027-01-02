package com.group38.support.M2_225101X;

/** Settings in one place. Override on the command line, e.g. -DbaseUrl=http://localhost:9090 */
public final class Config {
    public static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String CLIENT_USER = "user";
    public static final String CLIENT_PASSWORD = "User@123";

    private Config() {
    }
}
