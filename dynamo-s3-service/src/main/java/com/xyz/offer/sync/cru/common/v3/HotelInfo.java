package com.xyz.offer.sync.cru.common.v3;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HotelInfo implements Serializable {
  @JsonProperty("hotelCode")
  private String hotelCode;

  @JsonProperty("policies")
  private Policies policies;

  @JsonProperty("profile")
  private Profile profile;

  public String getHotelCode() {
    return this.hotelCode;
  }

  public void setHotelCode(String hotelCode) {
    this.hotelCode = hotelCode;
  }

  public Policies getPolicies() {
    return this.policies;
  }

  public void setPolicies(Policies policies) {
    this.policies = policies;
  }

  public Profile getProfile() {
    return profile;
  }

  public void setProfile(Profile profile) {
    this.profile = profile;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
