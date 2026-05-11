package com.xyz.offer.sync.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

import org.apache.commons.io.IOUtils;

public class ResettableStreamHttpServletRequest extends HttpServletRequestWrapper {
  private byte[] rawData;
  private HttpServletRequest request;
  private ResettableServletInputStream servletStream;

  public ResettableStreamHttpServletRequest(HttpServletRequest request) {
    super(request);
    this.request = request;
    this.servletStream = new ResettableServletInputStream();
  }

  public void resetInputStream() {
    servletStream.stream = new java.io.ByteArrayInputStream(rawData);
  }

  @Override
  public ServletInputStream getInputStream() throws IOException {
    if (rawData == null) {
      rawData = IOUtils.toByteArray(this.request.getReader());
      servletStream.stream = new java.io.ByteArrayInputStream(rawData);
    }
    return servletStream;
  }

  @Override
  public BufferedReader getReader() throws IOException {
    if (rawData == null) {
      rawData = IOUtils.toByteArray(this.request.getReader());
      servletStream.stream = new java.io.ByteArrayInputStream(rawData);
    }
    return new BufferedReader(new InputStreamReader(servletStream));
  }

  private class ResettableServletInputStream extends ServletInputStream {

    private java.io.InputStream stream;

    @Override
    public int read() throws IOException {
      return stream.read();
    }

    @Override
    public boolean isFinished() {
      return false;
    }

    @Override
    public boolean isReady() {
      return false;
    }

    @Override
    public void setReadListener(javax.servlet.ReadListener readListener) {

    }
  }
}
