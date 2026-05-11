package com.xyz.offer.sync.rolesAndPermission.model.request.comm;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Reservation implements Serializable {

  @JsonProperty("confirmationNumber")
  private String confirmationNumber;
  @JsonProperty("lastName")
  private String lastName;
}
