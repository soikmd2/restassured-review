package com.example.restassured.tests;

import com.example.restassured.clients.AuthClient;
import com.example.restassured.clients.BookingClient;
import com.example.restassured.models.BookingRequest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class BookingCrudTest {

  private final AuthClient auth = new AuthClient();
  private final BookingClient booking = new BookingClient();

  @Test
  void should_create_get_update_and_delete_booking() {
    // 1) Create
    BookingRequest createReq = TestDataFactory.bookingRequest();
    int id = booking.createBooking(createReq);
    assertThat(id, greaterThan(0));

    // 2) Get and validate key fields (functional contract)
    BookingRequest fetched = booking.getBooking(id);
    assertThat(fetched.firstname, equalTo(createReq.firstname));
    assertThat(fetched.lastname, equalTo(createReq.lastname));
    assertThat(fetched.totalprice, equalTo(createReq.totalprice));
    assertThat(fetched.bookingdates.checkin, not(blankOrNullString()));
    assertThat(fetched.bookingdates.checkout, not(blankOrNullString()));

    // 3) Auth + Update
    String token = auth.createToken("admin", "password123");
    BookingRequest updateReq = TestDataFactory.bookingRequestUpdated();
    booking.updateBooking(id, updateReq, token);

    BookingRequest updated = booking.getBooking(id);
    assertThat(updated.firstname, equalTo(updateReq.firstname));
    assertThat(updated.totalprice, equalTo(updateReq.totalprice));
    assertThat(updated.additionalneeds, equalTo(updateReq.additionalneeds));

    // 4) Delete (best-effort cleanup)
    booking.deleteBooking(id, token);
  }
}
