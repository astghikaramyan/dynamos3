package com.xyz.offer.sync.batch.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.xyz.offer.sync.batch.constants.BatchConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
public class JobExecutionService {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(JobExecutionService.class);

  @Value("${offer.batch.job.endpoint.url}")
  private String jobExecutionUrl;

  @Autowired
  private RestTemplate offerBatchTemplate;

  public String executeJob(String fileName, String key) {
    LOGGER.debug("Call executeJob Api");
    try {
      if (StringUtils.isBlank(fileName) || StringUtils.isBlank(key)) {
        LOGGER.debug("executeJob failed either fileName or key value is null {}, {}", fileName, key);
        return null;
      }
      HttpEntity<Map<String, Object>> entity = prepareHeaders();
      Map<String, Object> requestParams = prepareRequestParams(fileName, key);
      LOGGER.debug("jobExecutionUrl {} ", jobExecutionUrl);
      ResponseEntity<String> response = offerBatchTemplate
          .exchange(jobExecutionUrl, HttpMethod.GET, entity, String.class, requestParams);
      if (response != null) {
        LOGGER.debug("response returned");
      }
    } catch (RestClientException e) {

      LOGGER.error("executeJob Service call failed. Couldn't retrieve executeJob details: {}",
          ExceptionUtils.getStackTrace(e));
    }
    return "SUCCESS";
  }

  private HttpEntity<Map<String, Object>> prepareHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
    return new HttpEntity<>(headers);
  }

  private Map<String, Object> prepareRequestParams(String fileName, String key) {
    Map<String, Object> requestParams = new HashMap<>();
    requestParams.put(BatchConstants.FILE_NAME, fileName);
    requestParams.put(BatchConstants.KEY, key);
    return requestParams;
  }
}
