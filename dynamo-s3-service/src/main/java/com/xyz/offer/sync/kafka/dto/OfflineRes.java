package com.xyz.offer.sync.kafka.dto;

import lombok.Data;

@Data
public class OfflineRes {

  String confirmationNumber;
  String createDate;
  int imageId;
  String version;
  String checkInDate;
  String checkOutDate;
  String hotelCode;
  String cancellationNumber;
  String thirdPartyConfirmationNumber;
  String token;
  String givenName;
  String surName;
  String email;
  String loyaltyId;
  String tapAgentId;
  String ratePlanCode;
  String iata;
  long TTL;
  String linkId;
  String linkType;
  String reservationSubType;
  String phone;
  String last4CreditCardDigits;

}
