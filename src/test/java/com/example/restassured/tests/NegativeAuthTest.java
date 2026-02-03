package com.example.restassured.tests;

import com.example.restassured.clients.BookingClient;
import com.example.restassured.models.BookingRequest;
import com.example.restassured.specs.ApiSpecs;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

class NegativeAuthTest {

  private final BookingClient booking = new BookingClient();

  @Test
  void should_fail_update_without_token() {
    BookingRequest createReq = TestDataFactory.bookingRequest();
    int id = booking.createBooking(createReq);

    BookingRequest updateReq = TestDataFactory.bookingRequestUpdated();

    // Missing auth cookie -> should be 403 on Restful-Booker
    given()
      .spec(ApiSpecs.requestSpec())
      .body(updateReq)
    .when()
      .put("/booking/{id}", id)
    .then()
      .log().ifValidationFails()
      .statusCode(403);
  }
}
