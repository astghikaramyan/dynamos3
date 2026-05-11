package com.xyz.offer.sync.search.model.response;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;

public class offerHotelReservation {

  @JsonProperty("checkInDate")
  private String checkInDate;

  @JsonProperty("checkOutDate")
  private String checkOutDate;

  @JsonProperty("token")
  private String token;

  @JsonProperty("confirmationNumber")
  private String confirmationNumber;

  @JsonProperty("confirmationDate")
  private String confirmationDate;

  @JsonProperty("imageId")
  private String imageId;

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

  @JsonProperty("version")
  private String version;

  @JsonProperty("rawData")
  private String rawData;

  @JsonProperty("linkId")
  private String linkId;

  @JsonProperty("linkType")
  private String linkType;

  @JsonProperty("reservationSubType")
  private String reservationSubType;

  @JsonProperty("phone")
  private String phone;

  @JsonProperty("last4CreditCardDigits")
  private String last4CreditCardDigits;

  @JsonProperty("tapAgentId")
  private String tapAgentId;

  @JsonProperty("ratePlanCode")
  private String ratePlanCode;

  public String getCheckInDate() {
    return checkInDate;
  }

  public void setCheckInDate(String checkInDate) {
    this.checkInDate = checkInDate;
  }

  public String getCheckOutDate() {
    return checkOutDate;
  }

  public void setCheckOutDate(String checkOutDate) {
    this.checkOutDate = checkOutDate;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public String getConfirmationNumber() {
    return confirmationNumber;
  }

  public void setConfirmationNumber(String confirmationNumber) {
    this.confirmationNumber = confirmationNumber;
  }

  public String getConfirmationDate() {
    return confirmationDate;
  }

  public void setConfirmationDate(String confirmationDate) {
    this.confirmationDate = confirmationDate;
  }

  public String getImageId() {
    return imageId;
  }

  public void setImageId(String imageId) {
    this.imageId = imageId;
  }

  public String getCancellationNumber() {
    return cancellationNumber;
  }

  public void setCancellationNumber(String cancellationNumber) {
    this.cancellationNumber = cancellationNumber;
  }

  public String getGivenName() {
    return givenName;
  }

  public void setGivenName(String givenName) {
    this.givenName = givenName;
  }

  public String getSurName() {
    return surName;
  }

  public void setSurName(String surName) {
    this.surName = surName;
  }

  public String getLoyaltyId() {
    return loyaltyId;
  }

  public void setLoyaltyId(String loyaltyId) {
    this.loyaltyId = loyaltyId;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getHotelMnemonic() {
    return hotelMnemonic;
  }

  public void setHotelMnemonic(String hotelMnemonic) {
    this.hotelMnemonic = hotelMnemonic;
  }

  public String getTravelAgentId() {
    return travelAgentId;
  }

  public void setTravelAgentId(String travelAgentId) {
    this.travelAgentId = travelAgentId;
  }

  public String getThirdPartyConfirmationNumber() {
    return thirdPartyConfirmationNumber;
  }

  public void setThirdPartyConfirmationNumber(String thirdPartyConfirmationNumber) {
    this.thirdPartyConfirmationNumber = thirdPartyConfirmationNumber;
  }

  public String getLinkId() {
    return linkId;
  }

  public void setLinkId(String linkId) {
    this.linkId = linkId;
  }

  public String getLinkType() {
    return linkType;
  }

  public void setLinkType(String linkType) {
    this.linkType = linkType;
  }

  public String getReservationSubType() {
    return reservationSubType;
  }

  public void setReservationSubType(String reservationSubType) {
    this.reservationSubType = reservationSubType;
  }

  public String getLast4CreditCardDigits() {
    return last4CreditCardDigits;
  }

  public void setLast4CreditCardDigits(String last4CreditCardDigits) {
    this.last4CreditCardDigits = last4CreditCardDigits;
  }

  public String getTapAgentId() {
    return tapAgentId;
  }

  public void setTapAgentId(String tapAgentId) {
    this.tapAgentId = tapAgentId;
  }

  public String getRatePlanCode() {
    return ratePlanCode;
  }

  public void setRatePlanCode(String ratePlanCode) {
    this.ratePlanCode = ratePlanCode;
  }

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public String getRawData() {
    return rawData;
  }

  public void setRawData(String rawData) {
    this.rawData = rawData;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
