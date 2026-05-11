package com.xyz.offer.sync.cru.model.response;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Address implements Serializable {

  @JsonProperty("line1")
  private String line1;

  @JsonProperty("line2")
  private String line2;

  @JsonProperty("line3")
  private String line3;

  @JsonProperty("line4")
  private String line4;

  @JsonProperty("locality1")
  private String locality1;

  @JsonProperty("locality2")
  private String locality2;

  @JsonProperty("postalCode")
  private String postalCode;

  @JsonProperty("region1")
  private String region1;

  @JsonProperty("region2")
  private String region2;

  @JsonProperty("countryCode")
  private String countryCode;

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
