package com.xyz.offer.sync.filter;

import java.io.IOException;
import java.util.List;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.inspection.core.Extractor;
import com.xyz.enterprise.inspection.core.InspectionMessage;
import com.xyz.enterprise.inspection.core.TrafficInspector;
import com.xyz.offer.sync.servlet.ResettableStreamHttpServletRequest;
import com.xyz.offer.sync.servlet.ResettableStreamHttpServletResponse;
import com.xyz.offer.sync.servlet.ServletRequestWrapper;

@Component
public class ServeltLoggingProvider implements Filter {

  private static final Logger LOGGER = LoggerFactory.getLogger(ServeltLoggingProvider.class);

  @Autowired
  private TrafficInspector trafficInspector;

  public ServeltLoggingProvider(TrafficInspector trafficInspector) {
    this.trafficInspector = trafficInspector;
  }

  @Override
  public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
      throws IOException, ServletException {
    HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
    ResettableStreamHttpServletRequest wrappedRequest = new ResettableStreamHttpServletRequest(httpServletRequest);
    HttpServletResponse httpServletResponse = (HttpServletResponse) servletResponse;
    ResettableStreamHttpServletResponse wrappedResponse = new ResettableStreamHttpServletResponse(httpServletResponse);
    String uri = wrappedRequest.getRequestURL().toString();
    List<Extractor> extractors = trafficInspector.getExtractorRegistry().find(uri);
    byte[] body = IOUtils.toByteArray(wrappedRequest.getInputStream());
    InspectionMessage ifMessage = traceRequest(httpServletRequest, body, extractors, uri);
    wrappedRequest.resetInputStream();
    filterChain.doFilter(wrappedRequest, wrappedResponse);
    traceResponse(wrappedResponse, ifMessage, extractors, uri);
  }

  private InspectionMessage traceRequest(HttpServletRequest request, byte[] body, List<Extractor> extractors,
                                         String uri) {

    LOGGER.debug("HttpServletRequest to uri ", uri);
    InspectionMessage ifMessage = null;

    if (CollectionUtils.isNotEmpty(extractors)) {
      try {
        ifMessage = trafficInspector
            .captureRequest(new ServletRequestWrapper(request, body), uri, extractors);
      } catch (Exception e) {
        LOGGER.warn("Could not log servlet request to {} : ", uri, e);
      }
    } else {
      LOGGER.debug("Extractors is empty");
    }
    return ifMessage;
  }

  private void traceResponse(ResettableStreamHttpServletResponse response, InspectionMessage requestInspectionMessage,
                             List<Extractor> extractors, String uri) {
    LOGGER.debug("RestTemplate RESPONSE from uri ", uri);
    if (!extractors.isEmpty()) {
      try {
        trafficInspector.captureResponse(response, uri, requestInspectionMessage, extractors);
      } catch (Exception e) {
        LOGGER.warn("Could not log rest template response from {} : ", uri, e);
      }
    } else {
      LOGGER.debug("Extractors is empty");
    }
  }

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
  }

  @Override
  public void destroy() {
  }
}
