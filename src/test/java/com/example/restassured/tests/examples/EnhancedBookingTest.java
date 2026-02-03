package com.example.restassured.tests.examples;

import com.example.restassured.clients.AuthClient;
import com.example.restassured.clients.BookingClient;
import com.example.restassured.helpers.TestDataGenerator;
import com.example.restassured.models.BookingDates;
import com.example.restassured.models.BookingRequest;
import com.example.restassured.tests.categories.TestTags;
import com.example.restassured.validators.BookingValidator;
import com.example.restassured.validators.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.example.restassured.specs.ApiSpecs.requestSpec;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Example test demonstrating all best practices:
 * - Allure reporting with annotations
 * - Builder pattern for models
 * - TestDataGenerator for realistic data
 * - Custom validators
 * - AssertJ fluent assertions
 * - Test tags for categorization
 * - Proper test organization
 */
@Epic("Booking Management")
@Feature("Booking CRUD Operations")
@DisplayName("Enhanced Booking Tests with Best Practices")
class EnhancedBookingTest {

  private final AuthClient auth = new AuthClient();
  private final BookingClient booking = new BookingClient();

  @Test
  @TestTags.Smoke
  @TestTags.Crud
  @Story("Create and retrieve booking")
  @DisplayName("Should create booking with generated data and retrieve it successfully")
  @Description("Creates a booking using Builder pattern and DataFaker, then retrieves and validates it")
  @Severity(SeverityLevel.CRITICAL)
  void shouldCreateAndRetrieveBooking() {
    // Given - Using Builder pattern and TestDataGenerator
    BookingRequest newBooking = BookingRequest.builder()
      .firstname(TestDataGenerator.firstName())
      .lastname(TestDataGenerator.lastName())
      .totalprice(TestDataGenerator.randomPrice(100, 1000))
      .depositpaid(true)
      .bookingdates(BookingDates.builder()
        .checkin(TestDataGenerator.futureDate(10))
        .checkout(TestDataGenerator.futureDate(15))
        .build())
      .additionalneeds("Breakfast")
      .build();

    // Validate booking before sending
    BookingValidator.validate(newBooking);

    // When
    int bookingId = createBookingWithAllure(newBooking);

    // Then - Using AssertJ
    assertThat(bookingId)
      .as("Booking ID should be positive")
      .isPositive();

    // Retrieve and validate
    BookingRequest retrieved = getBookingWithAllure(bookingId);

    assertThat(retrieved.getFirstname())
      .as("First name should match")
      .isEqualTo(newBooking.getFirstname());

    assertThat(retrieved.getLastname())
      .as("Last name should match")
      .isEqualTo(newBooking.getLastname());

    assertThat(retrieved.getTotalprice())
      .as("Total price should match")
      .isEqualTo(newBooking.getTotalprice());
  }

  @Test
  @TestTags.Regression
  @TestTags.Negative
  @Story("Error handling")
  @DisplayName("Should return 404 for non-existent booking")
  @Description("Validates proper error handling when requesting a booking that doesn't exist")
  @Severity(SeverityLevel.NORMAL)
  void shouldReturn404ForNonExistentBooking() {
    int nonExistentId = 999999999;

    Response response = given()
      .spec(requestSpec())
    .when()
      .get("/booking/{id}", nonExistentId)
    .then()
      .extract().response();

    // Using custom ResponseValidator
    ResponseValidator.validate(response)
      .statusCode(404)
      .contentType("text/plain");
  }

  @Test
  @TestTags.Contract
  @Story("Response validation")
  @DisplayName("Should validate response structure and performance")
  @Description("Validates response contains all required fields and meets performance SLA")
  @Severity(SeverityLevel.NORMAL)
  void shouldValidateResponseStructure() {
    Response response = given()
      .spec(requestSpec())
    .when()
      .get("/booking")
    .then()
      .extract().response();

    // Using custom validator with fluent API
    ResponseValidator.validate(response)
      .statusCode(200)
      .contentType("application/json")
      .responseTimeBelow(3000)
      .bodyNotEmpty()
      .jsonArrayNotEmpty("$");
  }

  @Step("Create booking via API")
  @Attachment(value = "Booking Request", type = "application/json")
  private int createBookingWithAllure(BookingRequest request) {
    return booking.createBooking(request);
  }

  @Step("Get booking by ID: {bookingId}")
  private BookingRequest getBookingWithAllure(int bookingId) {
    return booking.getBooking(bookingId);
  }
}
