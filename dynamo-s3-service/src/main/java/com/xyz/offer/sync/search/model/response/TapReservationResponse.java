package com.xyz.offer.sync.search.model.response;

public record TapReservationResponse(String confirmationNumber, String confirmationDate, Period period,
                                     GuestName guestName, String hotel, String ratePlanCode) {

  public record Period(String start, String end) {
  }

  public record GuestName(String given, String surname) {
  }
}