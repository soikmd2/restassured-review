package com.example.restassured.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Enhanced configuration loader supporting multiple environments.
 * Usage: -Denv=qa (default: dev)
 */
public final class EnvironmentConfig {
  private static final Properties properties = new Properties();
  private static final String DEFAULT_ENV = "dev";

  static {
    loadProperties();
  }

  private EnvironmentConfig() {}

  private static void loadProperties() {
    String env = System.getProperty("env", DEFAULT_ENV);
    String propertiesFile = String.format("environments/%s.properties", env);

    try (InputStream input = EnvironmentConfig.class.getClassLoader()
        .getResourceAsStream(propertiesFile)) {
      if (input == null) {
        throw new IllegalStateException(
          "Unable to find environment config: " + propertiesFile
        );
      }
      properties.load(input);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load environment config", e);
    }
  }

  public static String get(String key) {
    String value = System.getProperty(key);
    if (value != null && !value.isBlank()) {
      return value.trim();
    }

    value = System.getenv(key.toUpperCase().replace('.', '_'));
    if (value != null && !value.isBlank()) {
      return value.trim();
    }

    value = properties.getProperty(key);
    if (value != null && !value.isBlank()) {
      return value.trim();
    }

    throw new IllegalArgumentException("Property not found: " + key);
  }

  public static String get(String key, String defaultValue) {
    try {
      return get(key);
    } catch (IllegalArgumentException e) {
      return defaultValue;
    }
  }

  public static int getInt(String key) {
    return Integer.parseInt(get(key));
  }

  public static int getInt(String key, int defaultValue) {
    try {
      return getInt(key);
    } catch (Exception e) {
      return defaultValue;
    }
  }

  public static boolean getBoolean(String key) {
    return Boolean.parseBoolean(get(key));
  }

  public static boolean getBoolean(String key, boolean defaultValue) {
    try {
      return getBoolean(key);
    } catch (Exception e) {
      return defaultValue;
    }
  }
}
