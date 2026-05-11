package com.xyz.offer.sync.rolesAndPermission.model.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xyz.offer.sync.rolesAndPermission.common.Permission;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class offerRolePermissionResponse implements Serializable {

  @JsonProperty("role")
  private String role;

  @JsonProperty("permission")
  private Permission permission;
}