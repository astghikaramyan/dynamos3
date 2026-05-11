package com.xyz.offer.sync.rolesAndPermission.model;

import org.springframework.data.annotation.Id;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@DynamoDBTable(tableName = "dynamic table")
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
@Data
public class offerRolePermissionEntity {

  @Id
  private offerRolesPermissionIdEntity offerRolesPermissionIdEntity;

  @Setter
  public String rolePermission;

  @DynamoDBAttribute(attributeName = "permission")
  public String getRolePermission() {
    return rolePermission;
  }

  public void setRolePermission(String rolePermission) {
    this.rolePermission = rolePermission;
  }

  @DynamoDBHashKey(attributeName = "pk")
  public String getPk() {
    return offerRolesPermissionIdEntity.getPk();
  }

  public void setPk(String pk) {
    getofferRolesPermissionIdEntity().setPk(pk);
  }

  @DynamoDBRangeKey(attributeName = "sk")
  public String getSk() {
    return offerRolesPermissionIdEntity.getSk();
  }

  public void setSk(String sk) {
    getofferRolesPermissionIdEntity().setSk(sk);
  }

  public void setofferRolesPermissionIdEntity(
      offerRolesPermissionIdEntity offerRolesPermissionIdEntity) {
    this.offerRolesPermissionIdEntity = offerRolesPermissionIdEntity;
  }

  private offerRolesPermissionIdEntity getofferRolesPermissionIdEntity() {
    if (offerRolesPermissionIdEntity == null) {
      offerRolesPermissionIdEntity = new offerRolesPermissionIdEntity();
    }
    return offerRolesPermissionIdEntity;
  }
}
