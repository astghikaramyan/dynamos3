package com.xyz.offer.sync.cru.common.v3;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Profile implements Serializable {
  @JsonProperty("hotelTimeZone")
  public String hotelTimeZone;

  @JsonProperty("timeZone")
  public String timeZone;

  public String getHotelTimeZone() {
    return hotelTimeZone;
  }

  public void setHotelTimeZone(String hotelTimeZone) {
    this.hotelTimeZone = hotelTimeZone;
  }

  public String getTimeZone() {
    return timeZone;
  }

  public void setTimeZone(String timeZone) {
    this.timeZone = timeZone;
  }
}
