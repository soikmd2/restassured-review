package com.example.restassured.clients;

import com.example.restassured.models.AuthRequest;
import com.example.restassured.models.AuthResponse;
import com.example.restassured.specs.ApiSpecs;

import static io.restassured.RestAssured.given;

public class AuthClient {

  /**
   * Restful-Booker default credentials (training API):
   * username: admin
   * password: password123
   */
  public String createToken(String username, String password) {
    AuthRequest req = new AuthRequest(username, password);

    AuthResponse res =
      given()
        .spec(ApiSpecs.requestSpec())
        .body(req)
      .when()
        .post("/auth")
      .then()
        .log().ifValidationFails()
        .statusCode(200)
        .extract().as(AuthResponse.class);

    if (res == null || res.token == null || res.token.isBlank()) {
      throw new IllegalStateException("Auth token was not returned by /auth.");
    }
    return res.token;
  }
}
