package com.example.restassured.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
  public String firstname;
  public String lastname;
  public int totalprice;
  public boolean depositpaid;
  public BookingDates bookingdates;
  public String additionalneeds;
}
