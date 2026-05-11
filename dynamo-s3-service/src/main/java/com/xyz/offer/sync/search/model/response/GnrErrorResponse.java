package com.xyz.offer.sync.search.model.response;

import java.io.Serializable;
import java.util.List;

public class offerErrorResponse implements Serializable {

  private int code;
  private String message;
  private String source;
  private List<offerErrorMessage> errors;

  public offerErrorResponse(int code, String message, String source, List<offerErrorMessage> errors) {
    this.code = code;
    this.message = message;
    this.source = source;
    this.errors = errors;
  }

  public offerErrorResponse(){

  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source)  {
    this.source = source;
  }

  public List<offerErrorMessage> getErrors() {
    return errors;
  }

  public void setErrors(List<offerErrorMessage> errors) {
    this.errors = errors;
  }
}
