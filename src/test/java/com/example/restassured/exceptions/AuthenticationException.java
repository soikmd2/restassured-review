package com.example.restassured.exceptions;

import io.restassured.response.Response;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends ApiTestException {

  public AuthenticationException(String message, Response response) {
    super("Authentication failed: " + message, response);
  }

  public AuthenticationException(String message) {
    super("Authentication failed: " + message, (Throwable) null);
  }
}
