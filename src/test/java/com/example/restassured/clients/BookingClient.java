package com.example.restassured.clients;

import com.example.restassured.models.BookingRequest;
import com.example.restassured.models.BookingResponse;
import com.example.restassured.specs.ApiSpecs;

import static io.restassured.RestAssured.given;

public class BookingClient {

  public int createBooking(BookingRequest request) {
    BookingResponse response =
      given()
        .spec(ApiSpecs.requestSpec())
        .body(request)
      .when()
        .post("/booking")
      .then()
        .log().ifValidationFails()
        // Restful-Booker commonly returns 200 on create
        .statusCode(200)
        .extract().as(BookingResponse.class);

    if (response == null) {
      throw new IllegalStateException("Create booking returned null response.");
    }
    return response.bookingid;
  }

  public BookingRequest getBooking(int bookingId) {
    return
      given()
        .spec(ApiSpecs.requestSpec())
      .when()
        .get("/booking/{id}", bookingId)
      .then()
        .log().ifValidationFails()
        .statusCode(200)
        .extract().as(BookingRequest.class);
  }

  /**
   * Update a booking. Restful-Booker expects auth via Cookie: token=<token>
   */
  public void updateBooking(int bookingId, BookingRequest request, String token) {
    given()
      .spec(ApiSpecs.requestSpec())
      .header("Cookie", "token=" + token)
      .body(request)
    .when()
      .put("/booking/{id}", bookingId)
    .then()
      .log().ifValidationFails()
      .statusCode(200);
  }

  /**
   * Delete a booking. Restful-Booker expects auth via Cookie: token=<token>
   */
  public void deleteBooking(int bookingId, String token) {
    given()
      .spec(ApiSpecs.requestSpec())
      .header("Cookie", "token=" + token)
    .when()
      .delete("/booking/{id}", bookingId)
    .then()
      .log().ifValidationFails()
      // Some environments return 201 on delete; accept 201 or 200.
      .statusCode(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.is(201), org.hamcrest.Matchers.is(200)));
  }
}
