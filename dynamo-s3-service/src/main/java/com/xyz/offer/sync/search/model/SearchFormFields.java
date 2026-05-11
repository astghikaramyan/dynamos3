package com.xyz.offer.sync.search.model;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum SearchFormFields {
  email,
  loyaltyId,
  token,
  cancellationNumber,
  confirmationNumber,
  thirdPartyConfirmationNumber,
  checkInDate,
  checkOutDate,
  givenName,
  hotelMnemonic,
  last4CreditCardDigits,
  surName,
  travelAgentId,
  tapAgentId,
  linkId,
  phone;

  public static List<String> stringValues() {
    return Stream.of(SearchFormFields.values()).map(SearchFormFields::name).collect(Collectors.toList());
  }
}
