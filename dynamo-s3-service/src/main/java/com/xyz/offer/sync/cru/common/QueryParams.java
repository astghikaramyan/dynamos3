package com.xyz.offer.sync.cru.common;

import java.io.Serializable;

public class QueryParams implements Serializable {

  private String eventType;
  private String confirmationNumber;
  private String confirmationDate;
  private String membershipNumber;
  private String hotelMnemonic;

  public String getEventType() {
    return eventType;
  }

  public void setEventType(String eventType) {
    this.eventType = eventType;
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

  public String getMembershipNumber() {
    return membershipNumber;
  }

  public void setMembershipNumber(String membershipNumber) {
    this.membershipNumber = membershipNumber;
  }

  public String getHotelMnemonic() {
    return hotelMnemonic;
  }

  public void setHotelMnemonic(String hotelMnemonic) {
    this.hotelMnemonic = hotelMnemonic;
  }

  public QueryParams() {
  }

  public static QueryParamsBuilder builder() {
    return new QueryParamsBuilder();
  }

  public QueryParams(QueryParams queryParams) {
    this.eventType = queryParams.getEventType();
    this.confirmationDate = queryParams.getConfirmationDate();
    this.confirmationNumber = queryParams.getConfirmationNumber();
    this.membershipNumber = queryParams.getMembershipNumber();
    this.hotelMnemonic = queryParams.getHotelMnemonic();
  }

  public static final class QueryParamsBuilder {

    private String eventType;
    private String confirmationNumber;
    private String confirmationDate;
    private String membershipNumber;
    private String hotelMnemonic;

    private QueryParamsBuilder() {
    }

    public QueryParamsBuilder eventType(String eventType) {
      this.eventType = eventType;
      return this;
    }

    public QueryParamsBuilder confirmationDate(String confirmationDate) {
      this.confirmationDate = confirmationDate;
      return this;
    }

    public QueryParamsBuilder membershipNumber(String membershipNumber) {
      this.membershipNumber = membershipNumber;
      return this;
    }

    public QueryParamsBuilder confirmationNumber(String confirmationNumber) {
      this.confirmationNumber = confirmationNumber;
      return this;
    }

    public QueryParamsBuilder hotelMnemonic(String hotelMnemonic) {
      this.hotelMnemonic = hotelMnemonic;
      return this;
    }

    public QueryParams build() {
      QueryParams queryParams = new QueryParams();
      queryParams.setEventType(eventType);
      queryParams.setConfirmationNumber(confirmationNumber);
      queryParams.setConfirmationDate(confirmationDate);
      queryParams.setMembershipNumber(membershipNumber);
      queryParams.setHotelMnemonic(hotelMnemonic);
      return queryParams;
    }
  }
}
