package com.xyz.offer.sync.kafka.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * offerReservationId - interface that represents the pk/sk for all offerReservation records
 */
@DynamoDBTable(tableName = "dynamic table")
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
@Data
public class offerReservationId {

  @Setter
  private String pk;

  @Setter
  private String sk;

  public offerReservationId(String pk) {
    this.pk = pk;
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
