package com.shopfusion.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration provider for Google OAuth 2.0 authentication.
 *
 * Resolution priority:
 * 1. Environment variables: GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET
 * 2. Java System properties: -Dgoogle.client.id, -Dgoogle.client.secret
 * 3. Optional classpath file: google.properties
 */
public final class GoogleAuthConfig {

    public static final String ENV_CLIENT_ID = "GOOGLE_CLIENT_ID";
    public static final String ENV_CLIENT_SECRET = "GOOGLE_CLIENT_SECRET";

    public static final String PROP_CLIENT_ID = "google.client.id";
    public static final String PROP_CLIENT_SECRET = "google.client.secret";

    private static final String PROPERTIES_FILE = "google.properties";

    private GoogleAuthConfig() {
    }

    public static boolean isOAuthConfigured() {
        String clientId = getClientId();
        String clientSecret = getClientSecret();
        return isValidValue(clientId) && isValidValue(clientSecret);
    }

    public static String getClientId() {
        return resolveProperty(ENV_CLIENT_ID, PROP_CLIENT_ID);
    }

    public static String getClientSecret() {
        return resolveProperty(ENV_CLIENT_SECRET, PROP_CLIENT_SECRET);
    }

    private static boolean isValidValue(String value) {
        return value != null && !value.isBlank() && !value.startsWith("YOUR_");
    }

    private static String resolveProperty(String envName, String propName) {
        String value = System.getenv(envName);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        value = System.getProperty(propName);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        Properties props = loadClasspathProperties();
        if (props != null) {
            value = props.getProperty(propName);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
            value = props.getProperty(envName);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        return null;
    }

    private static Properties loadClasspathProperties() {
        try (InputStream is = GoogleAuthConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                return props;
            }
        } catch (IOException ignored) {
        }
        return null;
    }
}
