package com.xyz.offer.sync.rolesAndPermission.model.request.comm;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoomUpgrade {

  @JsonProperty("reservations")
  private List<Reservation> reservations;
}
