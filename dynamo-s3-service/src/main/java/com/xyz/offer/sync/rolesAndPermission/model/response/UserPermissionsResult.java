package com.xyz.offer.sync.rolesAndPermission.model.response;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xyz.offer.sync.rolesAndPermission.common.UserPermission;

/**
 * UserPermissionsResult
 */
public class UserPermissionsResult {

  @JsonProperty("userId")
  private String userId = null;

  @JsonProperty("userPermission")
  private UserPermission userPermission = null;

  public UserPermissionsResult userPermission(UserPermission userPermission) {
    this.userPermission = userPermission;
    return this;
  }

  /**
   * Get userPermission
   *
   * @return userPermission
   **/
  public UserPermission getUserPermission() {
    return userPermission;
  }

  public void setUserPermission(UserPermission userPermission) {
    this.userPermission = userPermission;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    UserPermissionsResult userPermissionsResult = (UserPermissionsResult) o;
    return Objects.equals(this.userPermission, userPermissionsResult.userPermission);
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(userId, userPermission);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class UserPermissionsResult {\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    userPermission: ").append(toIndentedString(userPermission)).append("\n");
    sb.append("}");
    return sb.toString();
  }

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
