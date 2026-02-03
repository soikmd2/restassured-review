package com.example.restassured.specs;

import com.example.restassured.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.io.PrintStream;
import java.util.UUID;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;
import static io.restassured.mapper.ObjectMapperType.JACKSON_2;

public final class ApiSpecs {
  private ApiSpecs() {}

  public static RequestSpecification requestSpec() {
    return new RequestSpecBuilder()
      .setBaseUri(ApiConfig.baseUrl())
      .setAccept(ContentType.JSON)
      .setContentType(ContentType.JSON)
      // Correlation-id "by default" (useful in real systems); harmless in Restful-Booker
      .addHeader("X-Correlation-Id", UUID.randomUUID().toString())
      .setConfig(config().objectMapperConfig(objectMapperConfig().defaultObjectMapperType(JACKSON_2)))
      .addFilter(logOnFailure())
      .build();
  }

  public static ResponseSpecification okJson() {
    return new ResponseSpecBuilder()
      .expectStatusCode(200)
      .expectContentType(ContentType.JSON)
      .build();
  }

  /**
   * Log request/response only when validation fails.
   * Keeps CI noise low while retaining debugging capability.
   */
  private static Filter logOnFailure() {
    return (FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) -> {
      Response response = ctx.next(req, res);
      // If later assertions fail, Rest Assured won't "automatically" replay logs.
      // So we implement a lightweight heuristic: log on 4xx/5xx by default.
      // Additionally, tests can use then().log().ifValidationFails().
      if (response.statusCode() >= 400) {
        PrintStream out = System.out;
        new RequestLoggingFilter(out).filter(req, res, ctx);
        new ResponseLoggingFilter(out).filter(req, res, ctx);
      }
      return response;
    };
  }
}
