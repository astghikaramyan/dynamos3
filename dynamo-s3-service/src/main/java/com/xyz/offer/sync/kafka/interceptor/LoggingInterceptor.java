package com.xyz.offer.sync.kafka.interceptor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

public class LoggingInterceptor implements ClientHttpRequestInterceptor {

  private static final Logger LOGGER = LoggerFactory.getLogger(LoggingInterceptor.class);

  @Override
  public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
      throws IOException {
    if (LOGGER.isDebugEnabled()) {
      traceRequest(request, body);

      ClientHttpResponse response = execution.execute(request, body);
      traceResponse(response);

      return response;
    } else {
      LOGGER.info("Sending Request: {}", request.getURI());
      return execution.execute(request, body);
    }
  }

  /**
   * Print request data to DEBUG level.
   *
   * @param request HttpRequest
   * @param body request body
   */
  private void traceRequest(HttpRequest request, byte[] body) {
    final String requestBody = new String(body, StandardCharsets.UTF_8);
    LOGGER.debug("Request\n"
        + "URI         : {}\n"
        + "Method      : {}\n"
        + "Headers     : {}\n"
        + "Request body: {}", request.getURI(), request.getMethod(), request.getHeaders(), requestBody);
  }

  private void traceResponse(ClientHttpResponse response) throws IOException {
    StringBuilder inputStringBuilder = new StringBuilder();
    BufferedReader bufferedReader = new BufferedReader(
        new InputStreamReader(response.getBody(), StandardCharsets.UTF_8));
    String line = bufferedReader.readLine();
    while (line != null) {
      inputStringBuilder.append(line);
      inputStringBuilder.append('\n');
      line = bufferedReader.readLine();
    }
    LOGGER.debug("Response:\n"
            + "Status code  : {}\n"
            + "Status text  : {}\n"
            + "Headers      : {}\n"
            + "Response body: {}", response.getStatusCode(), response.getStatusText(), response.getHeaders(),
        inputStringBuilder);
  }
}
