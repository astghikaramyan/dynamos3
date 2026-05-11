package com.xyz.offer.sync.inspection.extractor;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.xyz.enterprise.inspection.core.Extractor;
import com.xyz.enterprise.inspection.core.InspectionMessage;
import com.xyz.enterprise.inspection.core.InspectionMessageExtractionException;
import com.xyz.enterprise.inspection.jaxrs.common.mapping.HeadersToInspectionMessageMapper;
import com.xyz.offer.sync.servlet.ServletRequestWrapper;

public class HttpServletClientHeaderExtractor implements Extractor {

  private HeadersToInspectionMessageMapper headersToIfMessageMapper;
  private static final String X_API_KEY = "x-xyz-api-key";

  public HttpServletClientHeaderExtractor() {
    this.headersToIfMessageMapper = new HeadersToInspectionMessageMapper();
  }

  public HttpServletClientHeaderExtractor(Map<String, String> headerMapping) {
    this.headersToIfMessageMapper = new HeadersToInspectionMessageMapper(headerMapping);
  }

  public void setHeaderMapping(Map<String, String> headerMapping) {
    this.headersToIfMessageMapper = new HeadersToInspectionMessageMapper(headerMapping);
  }

  public InspectionMessage extractFromRequest(Object obj)
      throws InspectionMessageExtractionException {
    ServletRequestWrapper servletRequestWrapper = (ServletRequestWrapper) obj;
    return this.extractFromHttpMessage(servletRequestWrapper.getRequest());
  }

  public InspectionMessage extractFromResponse(Object obj) {
    return null;
  }

  private InspectionMessage extractFromHttpMessage(HttpServletRequest httpServletRequest)
      throws InspectionMessageExtractionException {

    final Map<String, String> headersMap = convertHeadersToMap(httpServletRequest);
    return this.headersToIfMessageMapper.mapHeadersToInspectionMessage(headersMap);
  }

  private Map<String, String> convertHeadersToMap(final HttpServletRequest httpServletRequest) {
    Map<String, String> headeMap = new HashMap<>();
    if (httpServletRequest != null && httpServletRequest.getHeaderNames() != null) {
      Iterator<String> headerIterator = httpServletRequest.getHeaderNames().asIterator();
      if (headerIterator != null) {
        while (headerIterator.hasNext()) {
          String headerName = headerIterator.next();
          headeMap.put(headerName, httpServletRequest.getHeader(headerName));
        }
        headeMap.remove(X_API_KEY);
      }
    }
    return headeMap;
  }
}
