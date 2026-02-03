package com.example.restassured.validators;

import io.restassured.response.Response;

import java.util.List;

/**
 * Custom validators for API responses.
 * Provides fluent, domain-specific validation methods.
 */
public final class ResponseValidator {

  private final Response response;

  private ResponseValidator(Response response) {
    this.response = response;
  }

  public static ResponseValidator validate(Response response) {
    return new ResponseValidator(response);
  }

  public ResponseValidator statusCode(int expected) {
    int actual = response.getStatusCode();
    if (actual != expected) {
      throw new AssertionError(
        String.format("Expected status %d but got %d. Body: %s",
          expected, actual, response.asString())
      );
    }
    return this;
  }

  public ResponseValidator statusCodeIn(int... expectedCodes) {
    int actual = response.getStatusCode();
    for (int expected : expectedCodes) {
      if (actual == expected) {
        return this;
      }
    }
    throw new AssertionError(
      String.format("Status %d not in expected list. Body: %s",
        actual, response.asString())
    );
  }

  public ResponseValidator hasHeader(String headerName) {
    if (response.getHeader(headerName) == null) {
      throw new AssertionError("Header not found: " + headerName);
    }
    return this;
  }

  public ResponseValidator headerEquals(String headerName, String expectedValue) {
    String actual = response.getHeader(headerName);
    if (!expectedValue.equals(actual)) {
      throw new AssertionError(
        String.format("Header '%s' expected '%s' but got '%s'",
          headerName, expectedValue, actual)
      );
    }
    return this;
  }

  public ResponseValidator contentType(String expectedContentType) {
    String actual = response.getContentType();
    if (actual == null || !actual.contains(expectedContentType)) {
      throw new AssertionError(
        String.format("Expected content-type '%s' but got '%s'",
          expectedContentType, actual)
      );
    }
    return this;
  }

  public ResponseValidator responseTimeBelow(long maxMillis) {
    long actual = response.getTime();
    if (actual > maxMillis) {
      throw new AssertionError(
        String.format("Response time %dms exceeded threshold %dms",
          actual, maxMillis)
      );
    }
    return this;
  }

  public ResponseValidator bodyNotEmpty() {
    String body = response.asString();
    if (body == null || body.isEmpty()) {
      throw new AssertionError("Response body is empty");
    }
    return this;
  }

  public ResponseValidator bodyContains(String text) {
    String body = response.asString();
    if (!body.contains(text)) {
      throw new AssertionError(
        String.format("Body does not contain '%s'. Body: %s", text, body)
      );
    }
    return this;
  }

  public ResponseValidator jsonPathExists(String path) {
    try {
      response.jsonPath().get(path);
    } catch (Exception e) {
      throw new AssertionError(
        String.format("JSON path '%s' not found in response", path)
      );
    }
    return this;
  }

  public <T> ResponseValidator jsonPathEquals(String path, T expectedValue) {
    T actual = response.jsonPath().get(path);
    if (!expectedValue.equals(actual)) {
      throw new AssertionError(
        String.format("JSON path '%s' expected '%s' but got '%s'",
          path, expectedValue, actual)
      );
    }
    return this;
  }

  public ResponseValidator jsonArrayNotEmpty(String path) {
    List<?> list = response.jsonPath().getList(path);
    if (list == null || list.isEmpty()) {
      throw new AssertionError(
        String.format("JSON array at '%s' is empty or null", path)
      );
    }
    return this;
  }

  public ResponseValidator jsonArraySize(String path, int expectedSize) {
    List<?> list = response.jsonPath().getList(path);
    int actual = list != null ? list.size() : 0;
    if (actual != expectedSize) {
      throw new AssertionError(
        String.format("JSON array at '%s' expected size %d but got %d",
          path, expectedSize, actual)
      );
    }
    return this;
  }

  public Response getResponse() {
    return response;
  }
}
