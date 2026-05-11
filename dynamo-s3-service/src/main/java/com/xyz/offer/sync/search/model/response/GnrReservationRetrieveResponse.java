package com.xyz.offer.sync.search.model.response;

import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xyz.offer.sync.rolesAndPermission.common.UserPermission;

public class offerReservationRetrieveResponse {

  @JsonProperty("retrieveCriteria")
  private String retrieveCriteria;

  @JsonProperty("numberImagesFound")
  private Integer numberImagesFound;

  @JsonProperty("usdConversionFactor")
  private String usdConversionFactor;

  @JsonProperty("results")
  private List<offerHotelReservation> results;

  @JsonProperty("userPermission")
  private UserPermission userPermission;

  public String getRetrieveCriteria() {
    return retrieveCriteria;
  }

  public void setRetrieveCriteria(String retrieveCriteria) {
    this.retrieveCriteria = retrieveCriteria;
  }

  public Integer getNumberImagesFound() {
    return numberImagesFound;
  }

  public void setNumberImagesFound(Integer numberImagesFound) {
    this.numberImagesFound = numberImagesFound;
  }

  public List<offerHotelReservation> getResults() {
    return results;
  }

  public void setResults(List<offerHotelReservation> results) {
    this.results = results;
  }

  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }

  public String getUsdConversionFactor() {
    return usdConversionFactor;
  }

  public void setUsdConversionFactor(String usdConversionFactor) {
    this.usdConversionFactor = usdConversionFactor;
  }

  public UserPermission getUserPermission() {
    return userPermission;
  }

  public void setUserPermission(UserPermission userPermission) {
    this.userPermission = userPermission;
  }

}
