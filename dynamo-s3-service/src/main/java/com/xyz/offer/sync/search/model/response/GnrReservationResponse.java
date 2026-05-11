package com.xyz.offer.sync.search.model.response;

import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xyz.offer.sync.rolesAndPermission.common.UserPermission;

public class offerReservationResponse {

  @JsonProperty("searchCriteria")
  private String searchCriteria;

  @JsonProperty("numberResultsFound")
  private Integer numberResultsFound;

  @JsonProperty("results")
  private List<offerHotelReservation> results;

  @JsonProperty("userPermission")
  private UserPermission userPermission;

  public String getSearchCriteria() {
    return searchCriteria;
  }

  public void setSearchCriteria(String searchCriteria) {
    this.searchCriteria = searchCriteria;
  }

  public Integer getNumberResultsFound() {
    return numberResultsFound;
  }

  public void setNumberResultsFound(Integer numberResultsFound) {
    this.numberResultsFound = numberResultsFound;
  }

  public List<offerHotelReservation> getResults() {
    return results;
  }

  public void setResults(List<offerHotelReservation> results) {
    this.results = results;
  }

  public UserPermission getUserPermission() {
    return userPermission;
  }

  public void setUserPermission(UserPermission userPermission) {
    this.userPermission = userPermission;
  }

  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
