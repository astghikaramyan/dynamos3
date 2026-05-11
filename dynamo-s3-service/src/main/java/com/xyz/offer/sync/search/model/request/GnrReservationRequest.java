package com.xyz.offer.sync.search.model.request;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class offerReservationRequest implements Serializable {

  @JsonProperty("checkInDate")
  private String checkInDate;

  @JsonProperty("checkOutDate")
  private String checkOutDate;

  @JsonProperty("last4CreditCardDigits")
  private String last4CreditCardDigits;

  @JsonProperty("confirmationNumber")
  private String confirmationNumber;

  @JsonProperty("cancellationNumber")
  private String cancellationNumber;

  @JsonProperty("givenName")
  private String givenName;

  @JsonProperty("surName")
  private String surName;

  @JsonProperty("loyaltyId")
  private String loyaltyId;

  @JsonProperty("email")
  private String email;

  @JsonProperty("hotelMnemonic")
  private String hotelMnemonic;

  @JsonProperty("travelAgentId")
  private String travelAgentId;

  @JsonProperty("thirdPartyConfirmationNumber")
  private String thirdPartyConfirmationNumber;

  @JsonProperty("token")
  private String token;

  @JsonProperty("linkId")
  private String linkId;

  @JsonProperty("phone")
  private String phone;

  @JsonProperty("tapAgentId")
  private String tapAgentId;

  @JsonProperty("ratePlanCode")
  private String ratePlanCode;

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}