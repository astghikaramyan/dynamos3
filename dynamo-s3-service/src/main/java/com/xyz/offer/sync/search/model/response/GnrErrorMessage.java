package com.xyz.offer.sync.search.model.response;

import java.io.Serializable;

public class offerErrorMessage implements Serializable {

  private int code;
  private String message;

  public void setMessage(String message) {
    this.message = message;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public offerErrorMessage(String message) {
    this.message = message;
  }

  public String getMessage() {
    return message;
  }
}
