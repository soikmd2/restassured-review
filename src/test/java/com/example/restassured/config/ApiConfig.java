package com.example.restassured.config;

public final class ApiConfig {
  private ApiConfig() {}

  /**
   * Base URL for the API under test.
   * Override with: -Dapi.baseUrl=https://...
   */
  public static String baseUrl() {
    String fromSysProp = System.getProperty("api.baseUrl");
    if (fromSysProp != null && !fromSysProp.isBlank()) {
      return fromSysProp.trim();
    }
    return "https://restful-booker.herokuapp.com";
  }
}
