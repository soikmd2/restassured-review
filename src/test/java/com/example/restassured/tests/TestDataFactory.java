package com.example.restassured.tests;

import com.example.restassured.models.BookingDates;
import com.example.restassured.models.BookingRequest;

import java.time.LocalDate;

public final class TestDataFactory {
  private TestDataFactory() {}

  public static BookingRequest bookingRequest() {
    BookingRequest req = new BookingRequest();
    req.firstname = "John";
    req.lastname = "Doe";
    req.totalprice = 123;
    req.depositpaid = true;

    // Use future-ish dates to avoid weird edge cases
    LocalDate today = LocalDate.now();
    req.bookingdates = new BookingDates(
      today.plusDays(10).toString(),
      today.plusDays(15).toString()
    );

    req.additionalneeds = "Breakfast";
    return req;
  }

  public static BookingRequest bookingRequestUpdated() {
    BookingRequest req = bookingRequest();
    req.firstname = "Jane";
    req.totalprice = 456;
    req.additionalneeds = "Late Checkout";
    return req;
  }
}
