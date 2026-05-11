package com.xyz.offer.sync.rolesAndPermission.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserPermission {
  @JsonProperty("permission")
  private Permission permission = null;

  @JsonProperty("aclType")
  private AclTypeEnum aclType;

  @JsonProperty("acls")
  private List<String> acls = null;

  public UserPermission permission(Permission permission) {
    this.permission = permission;
    return this;
  }

  /**
   * Get permission
   *
   * @return permission
   **/
  public Permission getPermission() {
    return permission;
  }

  public void setPermission(Permission permission) {
    this.permission = permission;
  }

  public UserPermission aclType(AclTypeEnum aclType) {
    this.aclType = aclType;
    return this;
  }

  /**
   * Get aclType
   *
   * @return aclType
   **/
  public AclTypeEnum getAclType() {
    return aclType;
  }

  public void setAclType(AclTypeEnum aclType) {
    this.aclType = aclType;
  }

  public UserPermission acls(List<String> acls) {
    this.acls = acls;
    return this;
  }

  public UserPermission addAclsItem(String aclsItem) {
    if (this.acls == null) {
      this.acls = new ArrayList<String>();
    }
    this.acls.add(aclsItem);
    return this;
  }

  /**
   * list of hotelMnemonics this user can can view, only present if aclType is USE_LIST
   *
   * @return acls
   **/
  public List<String> getAcls() {
    return acls;
  }

  public void setAcls(List<String> acls) {
    this.acls = acls;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    UserPermission userPermission = (UserPermission) o;
    return Objects.equals(this.permission, userPermission.permission)
        && Objects.equals(this.aclType, userPermission.aclType)
        && Objects.equals(this.acls, userPermission.acls);
  }

  @Override
  public int hashCode() {
    return Objects.hash(permission, aclType, acls);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class UserPermission {\n");

    sb.append("    permission: ").append(toIndentedString(permission)).append("\n");
    sb.append("    aclType: ").append(toIndentedString(aclType)).append("\n");
    sb.append("    acls: ").append(toIndentedString(acls)).append("\n");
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
