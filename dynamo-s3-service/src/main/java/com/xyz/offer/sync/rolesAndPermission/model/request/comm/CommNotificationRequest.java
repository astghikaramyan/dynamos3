package com.xyz.offer.sync.rolesAndPermission.model.request.comm;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommNotificationRequest implements Serializable {

  @JsonProperty("memberNumber")
  private String memberNumber;
  @JsonProperty("confirmationNumber")
  private String confirmationNumber;
  @JsonProperty("triggerId")
  private String triggerId;
}
