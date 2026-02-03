package com.example.restassured.tests;

import com.example.restassured.clients.AuthClient;
import com.example.restassured.clients.BookingClient;
import com.example.restassured.models.BookingRequest;
import com.example.restassured.specs.ApiSpecs;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

class SchemaContractTest {

  private final BookingClient booking = new BookingClient();
  private final AuthClient auth = new AuthClient();

  @Test
  void should_match_booking_list_schema() {
    given()
      .spec(ApiSpecs.requestSpec())
    .when()
      .get("/booking")
    .then()
      .log().ifValidationFails()
      .statusCode(200)
      .body(matchesJsonSchemaInClasspath("schemas/booking-list.schema.json"));
  }

  @Test
  void should_match_booking_schema_for_created_booking() {
    int id = booking.createBooking(TestDataFactory.bookingRequest());

    given()
      .spec(ApiSpecs.requestSpec())
    .when()
      .get("/booking/{id}", id)
    .then()
      .log().ifValidationFails()
      .statusCode(200)
      .body(matchesJsonSchemaInClasspath("schemas/booking.schema.json"));

    // Cleanup (best-effort)
    String token = auth.createToken("admin", "password123");
    booking.deleteBooking(id, token);
  }
}
