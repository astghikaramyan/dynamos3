package com.xyz.offer.sync.kafka.model;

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

/**
 * offerReservation - represents a offer reservation as it exists in DynamoDB
 */
@DynamoDBTable(tableName = "dynamic table")
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
@Data
public class offerReservation {

  @Id
  private offerReservationId offerReservationId;

  @Setter
  private String cf;
  @Setter
  private String cd;
  @Setter
  private Integer im;
  @Setter
  private String v;
  @Setter
  private String ci;
  @Setter
  private String co;
  @Setter
  private String mn;
  @Setter
  private String cx;
  @Setter
  private String thirdPartyConfirmationNumber;
  @Setter
  private String cc;
  @Setter
  private String em;
  @Setter
  private String gn;
  @Setter
  private Long TTL;
  @Setter
  private String ly;
  @Setter
  private String tapAgentId;
  @Setter
  private String ratePlanCode;
  @Setter
  private String sn;
  @Setter
  private String iata;
  @Setter
  private String linkId;
  @Setter
  private String linkType;
  @Setter
  private String reservationSubType;
  @Setter
  private String phone;
  @Setter
  private String last4CreditCardDigits;

  @DynamoDBHashKey(attributeName = "pk")
  public String getPk() {
    return offerReservationId.getPk();
  }

  public void setPk(String pk) {
    getofferReservationId().setPk(pk);
  }

  @DynamoDBRangeKey(attributeName = "sk")
  public String getSk() {
    return offerReservationId.getSk();
  }

  public void setSk(String sk) {
    getofferReservationId().setSk(sk);
  }

  @DynamoDBAttribute(attributeName = "cc")
  public String getCc() {
    return this.cc;
  }

  @DynamoDBAttribute(attributeName = "cd")
  public String getCd() {
    return this.cd;
  }

  @DynamoDBAttribute(attributeName = "mn")
  public String getMn() {
    return this.mn;
  }

  @DynamoDBAttribute(attributeName = "cf")
  public String getCf() {
    return this.cf;
  }

  @DynamoDBAttribute(attributeName = "im")
  public Integer getIm() {
    return this.im;
  }

  @DynamoDBAttribute(attributeName = "ci")
  public String getCi() {
    return this.ci;
  }

  @DynamoDBAttribute(attributeName = "gn")
  public String getGn() {
    return this.gn;
  }

  @DynamoDBAttribute(attributeName = "em")
  public String getEm() {
    return this.em;
  }

  @DynamoDBAttribute(attributeName = "co")
  public String getCo() {
    return this.co;
  }

  @DynamoDBAttribute(attributeName = "TTL")
  public Long getTTL() {
    return this.TTL;
  }

  @DynamoDBAttribute(attributeName = "ly")
  public String getLy() {
    return this.ly;
  }

  @DynamoDBAttribute(attributeName = "tapAgentId")
  public String getTapAgentId() {
    return this.tapAgentId;
  }

  @DynamoDBAttribute(attributeName = "ratePlanCode")
  public String getRatePlanCode() {
    return this.ratePlanCode;
  }

  @DynamoDBAttribute(attributeName = "v")
  public String getV() {
    return this.v;
  }

  @DynamoDBAttribute(attributeName = "sn")
  public String getSn() {
    return this.sn;
  }

  @DynamoDBAttribute(attributeName = "cx")
  public String getCx() {
    return this.cx;
  }

  @DynamoDBAttribute(attributeName = "3p")
  public String getThirdPartyConfirmationNumber() {
    return this.thirdPartyConfirmationNumber;
  }

  @DynamoDBAttribute(attributeName = "linkId")
  public String getLinkId() {
    return this.linkId;
  }

  @DynamoDBAttribute(attributeName = "phone")
  public String getPhone() {
    return this.phone;
  }

  @DynamoDBAttribute(attributeName = "last4CreditCardDigits")
  public String getLast4CreditCardDigits() {
    return this.last4CreditCardDigits;
  }

  private offerReservationId getofferReservationId() {
    if (offerReservationId == null) {
      offerReservationId = new offerReservationId();
    }
    return offerReservationId;
  }
}
