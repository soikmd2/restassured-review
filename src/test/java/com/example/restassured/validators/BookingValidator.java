package com.example.restassured.validators;

import com.example.restassured.models.BookingRequest;

/**
 * Domain-specific validator for Booking objects.
 * Validates business rules and data integrity.
 */
public final class BookingValidator {

  private BookingValidator() {}

  public static void validate(BookingRequest booking) {
    if (booking == null) {
      throw new IllegalArgumentException("Booking cannot be null");
    }

    validateName(booking.firstname, "firstname");
    validateName(booking.lastname, "lastname");
    validatePrice(booking.totalprice);
    validateDates(booking);
  }

  private static void validateName(String name, String fieldName) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException(fieldName + " cannot be null or empty");
    }
    if (name.length() > 50) {
      throw new IllegalArgumentException(fieldName + " cannot exceed 50 characters");
    }
  }

  private static void validatePrice(int price) {
    if (price < 0) {
      throw new IllegalArgumentException("Price cannot be negative");
    }
    if (price > 1_000_000) {
      throw new IllegalArgumentException("Price cannot exceed 1,000,000");
    }
  }

  private static void validateDates(BookingRequest booking) {
    if (booking.bookingdates == null) {
      throw new IllegalArgumentException("Booking dates cannot be null");
    }
    if (booking.bookingdates.checkin == null || booking.bookingdates.checkin.isBlank()) {
      throw new IllegalArgumentException("Check-in date cannot be null or empty");
    }
    if (booking.bookingdates.checkout == null || booking.bookingdates.checkout.isBlank()) {
      throw new IllegalArgumentException("Check-out date cannot be null or empty");
    }
  }

  /**
   * Validates that two bookings are equal for testing purposes.
   */
  public static void assertBookingsEqual(
      BookingRequest expected,
      BookingRequest actual,
      String... fieldsToIgnore) {

    if (expected == null && actual == null) {
      return;
    }
    if (expected == null || actual == null) {
      throw new AssertionError("One booking is null");
    }

    boolean ignoreAdditionalNeeds = contains(fieldsToIgnore, "additionalneeds");

    if (!expected.firstname.equals(actual.firstname)) {
      throw new AssertionError(
        String.format("Firstname mismatch: expected '%s' but got '%s'",
          expected.firstname, actual.firstname)
      );
    }

    if (!expected.lastname.equals(actual.lastname)) {
      throw new AssertionError(
        String.format("Lastname mismatch: expected '%s' but got '%s'",
          expected.lastname, actual.lastname)
      );
    }

    if (expected.totalprice != actual.totalprice) {
      throw new AssertionError(
        String.format("Price mismatch: expected %d but got %d",
          expected.totalprice, actual.totalprice)
      );
    }

    if (!ignoreAdditionalNeeds &&
        !safeEquals(expected.additionalneeds, actual.additionalneeds)) {
      throw new AssertionError(
        String.format("Additional needs mismatch: expected '%s' but got '%s'",
          expected.additionalneeds, actual.additionalneeds)
      );
    }
  }

  private static boolean contains(String[] array, String value) {
    if (array == null) return false;
    for (String s : array) {
      if (s != null && s.equals(value)) {
        return true;
      }
    }
    return false;
  }

  private static boolean safeEquals(Object a, Object b) {
    if (a == null && b == null) return true;
    if (a == null || b == null) return false;
    return a.equals(b);
  }
}
