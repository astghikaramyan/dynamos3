package com.xyz.offer.sync.rolesAndPermission.common;

import java.util.ArrayList;

import lombok.Data;

/**
 * list of RolePermission
 */
@Data
public class RolePermissions extends ArrayList<RolePermission> {

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }

}
