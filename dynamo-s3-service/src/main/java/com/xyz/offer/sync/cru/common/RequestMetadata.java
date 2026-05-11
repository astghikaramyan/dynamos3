package com.xyz.offer.sync.cru.common;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.xyz.offer.sync.search.model.request.offerHeaders;

public class RequestMetadata implements Serializable {

  private QueryParams queryParams;
  private offerHeaders offerHeaders;

  public RequestMetadata(RequestMetadata requestMetadata) {
    this.queryParams = requestMetadata.getQueryParams();
    this.offerHeaders = requestMetadata.getofferHeaders();
  }

  public RequestMetadata(QueryParams queryParams, offerHeaders offerHeaders) {
    this.queryParams = queryParams;
    this.offerHeaders = offerHeaders;
  }

  public static RequestMetadataBuilder builder() {
    return new RequestMetadataBuilder();
  }

  public RequestMetadata() {
    offerHeaders = new offerHeaders();
    queryParams = new QueryParams();
  }

  public QueryParams getQueryParams() {
    return queryParams;
  }

  public void setQueryParams(QueryParams queryParams) {
    this.queryParams = queryParams;
  }

  public offerHeaders getofferHeaders() {
    return offerHeaders;
  }

  public void setofferHeaders(offerHeaders offerHeaders) {
    this.offerHeaders = offerHeaders;
  }

  @Override
  public String toString() {
    return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
  }

  public static final class RequestMetadataBuilder {

    private QueryParams queryParams;
    private offerHeaders offerHeaders;

    private RequestMetadataBuilder() {
      offerHeaders = new offerHeaders();
      queryParams = new QueryParams();
    }

    public RequestMetadataBuilder queryParams(QueryParams queryParams) {
      this.queryParams = queryParams;
      return this;
    }

    public RequestMetadataBuilder offerHeaders(offerHeaders offerHeaders) {
      this.offerHeaders = offerHeaders;
      return this;
    }

    public RequestMetadata build() {
      return new RequestMetadata(queryParams, offerHeaders);
    }

  }
}