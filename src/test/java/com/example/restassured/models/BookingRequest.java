package com.example.restassured.models;

public class BookingRequest {
  public String firstname;
  public String lastname;
  public int totalprice;
  public boolean depositpaid;
  public BookingDates bookingdates;
  public String additionalneeds;

  public BookingRequest() {}
}
