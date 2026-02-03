package com.example.restassured.tests;

import com.example.restassured.specs.ApiSpecs;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class BookingSmokeTest {

  @Test
  void should_list_booking_ids() {
    given()
      .spec(ApiSpecs.requestSpec())
    .when()
      .get("/booking")
    .then()
      .log().ifValidationFails()
      .statusCode(200)
      .contentType(containsString("application/json"))
      .body("$", is(not(empty())))
      .body("[0].bookingid", isA(Integer.class));
  }
}
