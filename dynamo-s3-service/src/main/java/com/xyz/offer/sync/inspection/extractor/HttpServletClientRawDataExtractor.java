package com.xyz.offer.sync.inspection.extractor;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.xyz.enterprise.inspection.core.Extractor;
import com.xyz.enterprise.inspection.core.InspectionMessage;
import com.xyz.enterprise.inspection.core.InspectionMessageExtractionException;
import com.xyz.offer.sync.servlet.ResettableStreamHttpServletResponse;
import com.xyz.offer.sync.servlet.ServletRequestWrapper;

public class HttpServletClientRawDataExtractor implements Extractor {

  private static final Logger LOGGER = LoggerFactory.getLogger(HttpServletClientRawDataExtractor.class);
  private static final String EMPTY_STRING = "";
  private static final String X_API_KEY = "x-xyz-api-key";

  public HttpServletClientRawDataExtractor() {
  }

  @Override
  public InspectionMessage extractFromRequest(Object message) throws InspectionMessageExtractionException {
    ServletRequestWrapper servletRequestWrapper = (ServletRequestWrapper) message;
    byte[] body = servletRequestWrapper.getBody();
    InspectionMessage inspectionMessage = new InspectionMessage();
    inspectionMessage.setRawData(new String(body));
    return inspectionMessage;
  }

  @Override
  public InspectionMessage extractFromResponse(Object message) throws InspectionMessageExtractionException {
    ResettableStreamHttpServletResponse response = (ResettableStreamHttpServletResponse) message;
    InspectionMessage inspectionMessage = new InspectionMessage();
    inspectionMessage.setRawData(this.readResponseStream(response));
    inspectionMessage.setResponseCode(response.getStatus());
    if (CollectionUtils.isEmpty(response.getHeaderNames())) {
      return inspectionMessage;
    } else {
      inspectionMessage.setHttpHeaders(getHttpHeaders(response));
      return inspectionMessage;
    }
  }

  private Map<String, String> getHttpHeaders(ResettableStreamHttpServletResponse servletResponse) {
    Map<String, String> httpHeadersMap = new HashMap<>();
    servletResponse.getHeaderNames().forEach(header -> httpHeadersMap.put(header, servletResponse.getHeader(header)));
    httpHeadersMap.remove(X_API_KEY);
    return httpHeadersMap;
  }

  private String readResponseStream(ResettableStreamHttpServletResponse wrappedResponse) {
    InputStream inputStream = null;
    try {
      byte[] body = wrappedResponse.getCopy();
      String rawData = IOUtils.toString(body);
      LOGGER.debug("RawData successfully extracted");
      return rawData;
    } catch (IllegalArgumentException illegalArgumentException) {
      LOGGER.debug("Response body is empty: ", illegalArgumentException);
    } finally {
      if (inputStream != null) {
        try {
          inputStream.reset();
        } catch (IOException ioException) {
          LOGGER.error("Failed to reset response body stream: ", ioException);
        }
      } else {
        LOGGER.debug("inputStream is null");
      }

    }

    return EMPTY_STRING;
  }
}