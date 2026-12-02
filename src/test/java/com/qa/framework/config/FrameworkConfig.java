package com.qa.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Properties;

public final class FrameworkConfig {

    private static final Properties DEFAULTS = loadDefaults();

    private FrameworkConfig() {
    }

    public static String baseUri() {
        String configured = setting("api.baseUri", "API_BASE_URI");
        URI uri;
        try {
            uri = URI.create(configured);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("api.baseUri must be a valid absolute HTTP(S) URI", exception);
        }

        String scheme = uri.getScheme();
        if (uri.getHost() == null
                || scheme == null
                || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalStateException("api.baseUri must be a valid absolute HTTP(S) URI");
        }

        return configured.replaceAll("/+$", "");
    }

    public static int connectTimeoutMs() {
        return positiveInteger("api.connectTimeoutMs", "API_CONNECT_TIMEOUT_MS");
    }

    public static int readTimeoutMs() {
        return positiveInteger("api.readTimeoutMs", "API_READ_TIMEOUT_MS");
    }

    private static int positiveInteger(String propertyName, String environmentName) {
        String configured = setting(propertyName, environmentName);
        int value;
        try {
            value = Integer.parseInt(configured);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(propertyName + " must be a positive integer", exception);
        }
        if (value <= 0) {
            throw new IllegalStateException(propertyName + " must be a positive integer");
        }
        return value;
    }

    private static String setting(String propertyName, String environmentName) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentName);
        }
        if (value == null || value.isBlank()) {
            value = DEFAULTS.getProperty(propertyName);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration: " + propertyName);
        }
        return value.trim();
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream input = FrameworkConfig.class.getClassLoader()
                .getResourceAsStream("config/framework.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: config/framework.properties");
            }
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load config/framework.properties", exception);
        }
    }
}
