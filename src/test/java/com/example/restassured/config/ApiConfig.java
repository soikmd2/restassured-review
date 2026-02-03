package com.example.restassured.config;

/**
 * API configuration using environment-aware config loader.
 * Supports: System Properties > Environment Variables > Properties File
 */
public final class ApiConfig {
  private ApiConfig() {}

  /**
   * Base URL for the API under test.
   * Priority: 1) -Dapi.baseUrl=... 2) API_BASE_URL env var 3) env properties file
   */
  public static String baseUrl() {
    return EnvironmentConfig.get("api.baseUrl", "https://restful-booker.herokuapp.com");
  }

  public static int timeout() {
    return EnvironmentConfig.getInt("api.timeout", 30000);
  }

  public static int retries() {
    return EnvironmentConfig.getInt("api.retries", 3);
  }

  public static String authUsername() {
    return EnvironmentConfig.get("auth.username", "admin");
  }

  public static String authPassword() {
    return EnvironmentConfig.get("auth.password", "password123");
  }
}
