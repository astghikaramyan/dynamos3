package com.xyz.offer.sync.cru.model.response;

import java.io.Serializable;
import java.util.Optional;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoomUpgradeEmailSuccessResponse implements Serializable {

  @JsonProperty("emailSent")
  private Boolean emailSent;

  @JsonProperty("emailSentDate")
  private String emailSentDate;

  /**
   * Get getemailSentDate
   *
   * @return String
   **/
  public String getEmailSentDate() {
    return Optional.ofNullable(emailSentDate)
        .map(String::toString)
        .orElse("");

  }

  public void setEmailSentDate(String emailSentDate) {
    this.emailSentDate = emailSentDate;
  }

  /**
   * Get getemailSentDate
   *
   * @return String
   **/

  public Boolean getEmailSent() {
    if (emailSent == null) {
      return false;
    }
    return emailSent;
  }

  public void setEmailSent(Boolean emailSent) {
    this.emailSent = emailSent;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }
}
