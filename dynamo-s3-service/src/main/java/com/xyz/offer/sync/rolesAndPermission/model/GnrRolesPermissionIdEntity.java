package com.xyz.offer.sync.rolesAndPermission.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@DynamoDBTable(tableName = "dynamic table")
@Slf4j
@AllArgsConstructor
@Data
public class offerRolesPermissionIdEntity {

  @Setter
  private String pk;

  @Setter
  private String sk;

  public offerRolesPermissionIdEntity(String pk) {
    this.pk = pk;
  }

  public offerRolesPermissionIdEntity() {
  }

  public void setSk(String sk) {
    this.sk = sk;
  }

  @DynamoDBHashKey(attributeName = "pk")
  public String getPk() {
    return pk;
  }

  @DynamoDBRangeKey(attributeName = "sk")
  public String getSk() {
    return sk;
  }
}
