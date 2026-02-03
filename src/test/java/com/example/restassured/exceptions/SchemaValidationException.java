package com.example.restassured.exceptions;

import io.restassured.response.Response;

/**
 * Exception thrown when schema validation fails.
 */
public class SchemaValidationException extends ApiTestException {

  public SchemaValidationException(String schemaName, Response response, Throwable cause) {
    super("Schema validation failed for: " + schemaName, cause);
  }

  public SchemaValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}
