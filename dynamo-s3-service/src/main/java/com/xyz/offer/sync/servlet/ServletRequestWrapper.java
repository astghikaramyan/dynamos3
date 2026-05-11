package com.xyz.offer.sync.servlet;

import javax.servlet.http.HttpServletRequest;

public class ServletRequestWrapper {
  private HttpServletRequest request;
  private byte[] body;

  public ServletRequestWrapper(HttpServletRequest request, byte[] body) {
    this.request = request;
    this.body = body;
  }

  public HttpServletRequest getRequest() {
    return request;
  }

  public void setRequest(HttpServletRequest request) {
    this.request = request;
  }

  public byte[] getBody() {
    return body;
  }

  public void setBody(byte[] body) {
    this.body = body;
  }
}