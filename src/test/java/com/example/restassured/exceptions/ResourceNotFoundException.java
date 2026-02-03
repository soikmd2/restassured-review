package com.example.restassured.exceptions;

import io.restassured.response.Response;

/**
 * Exception thrown when resource is not found (404).
 */
public class ResourceNotFoundException extends ApiTestException {

  public ResourceNotFoundException(String resourceType, int resourceId, Response response) {
    super(String.format("%s with id %d not found", resourceType, resourceId), response);
  }

  public ResourceNotFoundException(String message, Response response) {
    super(message, response);
  }
}
