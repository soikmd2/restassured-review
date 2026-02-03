package com.example.restassured.helpers;

import net.datafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Helper for generating realistic test data using DataFaker.
 * Provides consistent, random test data for better test coverage.
 */
public final class TestDataGenerator {

  private static final Faker faker = new Faker(Locale.US);
  private static final DateTimeFormatter DATE_FORMATTER =
    DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private TestDataGenerator() {}

  public static String firstName() {
    return faker.name().firstName();
  }

  public static String lastName() {
    return faker.name().lastName();
  }

  public static String fullName() {
    return faker.name().fullName();
  }

  public static String email() {
    return faker.internet().emailAddress();
  }

  public static String phoneNumber() {
    return faker.phoneNumber().phoneNumber();
  }

  public static int randomPrice(int min, int max) {
    return faker.number().numberBetween(min, max);
  }

  public static String futureDate(int daysFromNow) {
    return LocalDate.now()
      .plusDays(daysFromNow)
      .format(DATE_FORMATTER);
  }

  public static String pastDate(int daysAgo) {
    return LocalDate.now()
      .minusDays(daysAgo)
      .format(DATE_FORMATTER);
  }

  public static String randomText(int wordCount) {
    return faker.lorem().sentence(wordCount);
  }

  public static String randomParagraph() {
    return faker.lorem().paragraph();
  }

  public static boolean randomBoolean() {
    return faker.bool().bool();
  }

  /**
   * Generates a correlation ID for request tracing.
   */
  public static String correlationId() {
    return faker.internet().uuid();
  }
}
