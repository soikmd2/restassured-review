package com.example.restassured.helpers;

import io.restassured.response.Response;

import java.util.concurrent.TimeUnit;

/**
 * Helper for common response validations and extractions.
 */
public final class ResponseHelper {

  private ResponseHelper() {}

  /**
   * Validates response time is within acceptable threshold.
   */
  public static void assertResponseTime(Response response, long maxMillis) {
    long responseTime = response.getTime();
    if (responseTime > maxMillis) {
      throw new AssertionError(
        String.format("Response time %dms exceeded threshold %dms",
          responseTime, maxMillis)
      );
    }
  }

  /**
   * Extracts header value safely.
   */
  public static String getHeader(Response response, String headerName) {
    String value = response.getHeader(headerName);
    if (value == null) {
      throw new IllegalStateException("Header not found: " + headerName);
    }
    return value;
  }

  /**
   * Checks if response contains header.
   */
  public static boolean hasHeader(Response response, String headerName) {
    return response.getHeader(headerName) != null;
  }

  /**
   * Gets response time in specified time unit.
   */
  public static long getResponseTime(Response response, TimeUnit unit) {
    return response.getTimeIn(unit);
  }

  /**
   * Pretty prints response body for debugging.
   */
  public static String prettyPrint(Response response) {
    return response.getBody().prettyPrint();
  }
}
