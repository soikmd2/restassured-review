package com.example.restassured.exceptions;

import io.restassured.response.Response;

/**
 * Base exception for API test failures.
 * Captures response details for better debugging.
 */
public class ApiTestException extends RuntimeException {

  private final int statusCode;
  private final String responseBody;

  public ApiTestException(String message, Response response) {
    super(buildMessage(message, response));
    this.statusCode = response != null ? response.getStatusCode() : -1;
    this.responseBody = response != null ? response.asString() : "N/A";
  }

  public ApiTestException(String message, Throwable cause) {
    super(message, cause);
    this.statusCode = -1;
    this.responseBody = "N/A";
  }

  private static String buildMessage(String message, Response response) {
    if (response == null) {
      return message;
    }
    return String.format("%s | Status: %d | Body: %s",
      message,
      response.getStatusCode(),
      response.asString()
    );
  }

  public int getStatusCode() {
    return statusCode;
  }

  public String getResponseBody() {
    return responseBody;
  }
}
