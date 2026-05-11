package com.xyz.offer.sync.cru.common.v3;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Policies implements Serializable {

  @JsonProperty("checkinTime")
  private String checkinTime;

  @JsonProperty("checkoutTime")
  private String checkoutTime;

  public String getCheckinTime() {
    return checkinTime;
  }

  public void setCheckinTime(String checkinTime) {
    this.checkinTime = checkinTime;
  }

  public String getCheckoutTime() {
    return checkoutTime;
  }

  public void setCheckoutTime(String checkoutTime) {
    this.checkoutTime = checkoutTime;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
