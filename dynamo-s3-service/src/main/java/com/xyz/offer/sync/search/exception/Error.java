package com.xyz.offer.sync.search.exception;

import org.apache.commons.lang.builder.ToStringBuilder;

public class Error {
  private String code;
  private String message;

  public Error(String code, String message) {
    this.code = code;
    this.message = message;
  }

  public Error() {
  }

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this);
  }

}
