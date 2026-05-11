package com.xyz.offer.sync.batch.model;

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
public class offerReservationBatchEntity {

  @Id
  private offerReservationBatchIdEntity offerReservationBatchIdEntity;

  @Setter
  private String startDate;

  @Setter
  private String fileName;
  @Setter
  private String EndDate;

  @Setter
  private Long processTimeMs;

  @Setter
  private String totalNoOfResults;

  @Setter
  private String status;

  @Setter
  private String totalNoOfSuccess;

  @Setter
  private String totalNoOfFailures;

  @Setter
  private String podName;

  @DynamoDBHashKey(attributeName = "pk")
  public String getPk() {
    return offerReservationBatchIdEntity.getPk();
  }

  public void setPk(String pk) {
    getofferReservationBatchIdEntity().setPk(pk);
  }

  @DynamoDBRangeKey(attributeName = "sk")
  public String getSk() {
    return offerReservationBatchIdEntity.getSk();
  }

  public void setSk(String sk) {
    getofferReservationBatchIdEntity().setSk(sk);
  }

  @DynamoDBAttribute(attributeName = "EndDate")
  public String getEndDate() {
    return EndDate;
  }

  @DynamoDBAttribute(attributeName = "fileName")
  public String getFileName() {
    return this.fileName;
  }

  @DynamoDBAttribute(attributeName = "startDate")
  public String getStartDate() {
    return this.startDate;
  }

  @DynamoDBAttribute(attributeName = "processTimeMs")
  public Long getProcessTimeMs() {
    return processTimeMs;
  }

  @DynamoDBAttribute(attributeName = "totalNoOfResults")
  public String getTotalNoOfResults() {
    return this.totalNoOfResults;
  }

  @DynamoDBAttribute(attributeName = "status")
  public String getStatus() {
    return status;
  }

  @DynamoDBAttribute(attributeName = "totalNoOfSuccess")
  public String getTotalNoOfSuccess() {
    return totalNoOfSuccess;
  }

  @DynamoDBAttribute(attributeName = "totalNoOfFailures")
  public String getTotalNoOfFailures() {
    return totalNoOfFailures;
  }

  @DynamoDBAttribute(attributeName = "podName")
  public String getPodName() {
    return podName;
  }

  private offerReservationBatchIdEntity getofferReservationBatchIdEntity() {
    if (offerReservationBatchIdEntity == null) {
      offerReservationBatchIdEntity = new offerReservationBatchIdEntity();
    }
    return offerReservationBatchIdEntity;
  }
}
