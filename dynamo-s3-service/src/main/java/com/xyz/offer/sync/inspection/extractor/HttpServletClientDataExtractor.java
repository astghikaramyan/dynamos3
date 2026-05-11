package com.xyz.offer.sync.inspection.extractor;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.xyz.enterprise.inspection.core.Extractor;
import com.xyz.enterprise.inspection.core.InspectionMessage;
import com.xyz.enterprise.inspection.core.InspectionMessageExtractionException;
import com.xyz.offer.sync.servlet.ResettableStreamHttpServletResponse;
import com.xyz.offer.sync.servlet.ServletRequestWrapper;

public class HttpServletClientDataExtractor implements Extractor {

  private static final String X_API_KEY = "x-xyz-api-key";

  private static final Logger LOGGER = LoggerFactory.getLogger(HttpServletClientDataExtractor.class);
  private static final String EMPTY_STRING = "";
  public static final String REGEX_PERMISSIONS = ".*/permissions.*";

  public HttpServletClientDataExtractor() {
  }

  public InspectionMessage extractFromRequest(Object message) throws InspectionMessageExtractionException {
    ServletRequestWrapper servletRequestWrapper = (ServletRequestWrapper) message;
    InspectionMessage inspectionMessage = new InspectionMessage();
    if (servletRequestWrapper.getRequest() != null) {
      inspectionMessage.setHttpVerb(servletRequestWrapper.getRequest().getMethod());

      setOperationNameforPermissionsApi(servletRequestWrapper, inspectionMessage);
      setOperationNameForRetrieveReservations(servletRequestWrapper, inspectionMessage);

      inspectionMessage.setServiceName("offerSyncService");
      inspectionMessage.setPath(servletRequestWrapper.getRequest().getRequestURI());
      if (StringUtils.isNoneBlank(servletRequestWrapper.getRequest().getQueryString())) {
        inspectionMessage.setPath(servletRequestWrapper.getRequest().getRequestURI()
            + "?" + servletRequestWrapper.getRequest().getQueryString());
      }

      inspectionMessage.setHttpHeaders(getHttpHeaders(servletRequestWrapper.getRequest()));
      if (!inspectionMessage.getHttpHeaders().isEmpty()) {
        inspectionMessage.setTransactionId(inspectionMessage.getHttpHeaders().get("xyz-transactionid"));
      }
      if (StringUtils.isNoneBlank(servletRequestWrapper.getRequest().getRequestURL())) {
        inspectionMessage.setUri(servletRequestWrapper.getRequest().getRequestURL().toString());
      }
      byte[] body = servletRequestWrapper.getBody();
      inspectionMessage.setRawData(new String(body));
    }
    return inspectionMessage;
  }

  private static void setOperationNameForRetrieveReservations(ServletRequestWrapper servletRequestWrapper,
                                                              InspectionMessage inspectionMessage) {
    if (servletRequestWrapper.getRequest().getRequestURI().matches(".*/offer/[0-9]*/.*")) {
      if (servletRequestWrapper.getRequest().getRequestURI().matches(".*/[0-9]*/.*/[0-9]*")) {
        inspectionMessage.setOperationName("getReservationImage");
      } else if (servletRequestWrapper.getRequest().getRequestURI().matches(".*/[0-9]*/.*")) {
        inspectionMessage.setOperationName("retrieveReservations");
      }
    }
  }

  private static void setOperationNameforPermissionsApi(ServletRequestWrapper servletRequestWrapper,
                                                        InspectionMessage inspectionMessage) {
    if (servletRequestWrapper.getRequest().getRequestURI().matches(REGEX_PERMISSIONS)) {
      if (servletRequestWrapper.getRequest().getMethod().equals("POST")) {
        inspectionMessage.setOperationName("addPermissions");
      } else if (servletRequestWrapper.getRequest().getMethod().equals("PUT")) {
        inspectionMessage.setOperationName("updatePermissions");
      } else if (servletRequestWrapper.getRequest().getMethod().equals("DELETE")) {
        inspectionMessage.setOperationName("deletePermissions");
      } else if (servletRequestWrapper.getRequest().getMethod().equals("GET")
          && servletRequestWrapper.getRequest().getRequestURI().matches(".*/permissions/.*")) {
        inspectionMessage.setOperationName("retrievePermissions");
      } else if (servletRequestWrapper.getRequest().getMethod().equals("GET")) {
        inspectionMessage.setOperationName("fetchPermissions");
      }
    }
  }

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

  private Map<String, String> getHttpHeaders(final HttpServletRequest httpServletRequest) {
    Map<String, String> headersMap = new HashMap<>();
    if (httpServletRequest.getHeaderNames() != null) {
      Iterator<String> headerIterator = httpServletRequest.getHeaderNames().asIterator();
      if (headerIterator != null) {
        while (headerIterator.hasNext()) {
          String headerName = headerIterator.next();
          headersMap.put(headerName, httpServletRequest.getHeader(headerName));
        }
      }
      headersMap.remove(X_API_KEY);
    }
    return headersMap;
  }

  private String readResponseStream(ResettableStreamHttpServletResponse wrappedResponse) {
    InputStream inputStream = null;
    try {
      byte[] body = wrappedResponse.getCopy();
      String rawData = IOUtils.toString(body);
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

  private Map<String, String> getHttpHeaders(ResettableStreamHttpServletResponse servletResponse) {
    Map<String, String> httpHeadersMap = new HashMap<>();
    servletResponse.getHeaderNames().forEach(header -> httpHeadersMap.put(header, servletResponse.getHeader(header)));
    httpHeadersMap.remove(X_API_KEY);
    return httpHeadersMap;
  }

}
