package com.xyz.offer.sync.search.dao;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.common.log.Application;
import com.xyz.enterprise.common.log.Error;
import com.xyz.enterprise.common.log.Request;
import com.xyz.enterprise.common.log.User;

public class offerLoggerData {

  public offerLoggerData() {
    this.logLevel = "INFO";
    this.timestamp = java.time.Instant.now().toString();
  }

  @JsonProperty("timestamp")
  String timestamp;
  @JsonProperty("logLevel")
  String logLevel;
  @JsonProperty("message")
  String message;
  @JsonProperty("application")
  Application application;
  @JsonProperty("user")
  User user;
  @JsonProperty("request")
  Request request;
  @JsonProperty("error")
  Error error;

  public Application getApplication() {
    return application;
  }

  public void setApplication(Application application) {
    this.application = application;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Error getError() {
    return error;
  }

  public void setError(Error error) {
    this.error = error;
  }

  public Request getRequest() {
    return request;
  }

  public void setRequest(Request request) {
    this.request = request;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  @Override
  public String toString() {
    ObjectMapper objectMapper = new ObjectMapper();
    try {
      return objectMapper.writeValueAsString(this);
    } catch (JsonProcessingException e) {
      return "Error converting object to JSON: " + e.getMessage();
    }
  }
}
