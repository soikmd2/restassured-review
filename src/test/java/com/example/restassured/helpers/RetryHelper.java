package com.example.restassured.helpers;

import io.restassured.response.Response;

import java.util.function.Supplier;

/**
 * Helper for implementing retry logic on flaky APIs.
 */
public final class RetryHelper {

  private RetryHelper() {}

  /**
   * Retries a request up to maxAttempts times.
   *
   * @param supplier The request to execute
   * @param maxAttempts Maximum number of attempts
   * @param delayMillis Delay between retries in milliseconds
   * @return Response from successful attempt
   */
  public static Response retryRequest(
      Supplier<Response> supplier,
      int maxAttempts,
      long delayMillis) {

    Response response = null;
    Exception lastException = null;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        response = supplier.get();
        if (response.getStatusCode() < 500) {
          return response;
        }
        System.out.println("Attempt " + attempt + " returned " +
          response.getStatusCode() + ", retrying...");
      } catch (Exception e) {
        lastException = e;
        System.out.println("Attempt " + attempt + " failed: " +
          e.getMessage() + ", retrying...");
      }

      if (attempt < maxAttempts) {
        sleep(delayMillis);
      }
    }

    if (lastException != null) {
      throw new RuntimeException(
        "Request failed after " + maxAttempts + " attempts",
        lastException
      );
    }

    return response;
  }

  /**
   * Retries with exponential backoff.
   */
  public static Response retryWithBackoff(
      Supplier<Response> supplier,
      int maxAttempts,
      long initialDelayMillis) {

    Response response = null;
    long delay = initialDelayMillis;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        response = supplier.get();
        if (response.getStatusCode() < 500) {
          return response;
        }
      } catch (Exception e) {
        if (attempt == maxAttempts) {
          throw new RuntimeException(
            "Request failed after " + maxAttempts + " attempts", e
          );
        }
      }

      if (attempt < maxAttempts) {
        sleep(delay);
        delay *= 2; // Exponential backoff
      }
    }

    return response;
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Retry interrupted", e);
    }
  }
}
