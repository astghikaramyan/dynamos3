package com.xyz.offer.sync.cru.dao;

import java.net.URI;
import java.util.Optional;

import javax.ws.rs.core.UriBuilder;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import com.xyz.offer.sync.cru.common.v3.HcsResponse;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;

@Component
public class HCMDao {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(HCMDao.class);

  @Value("${hcs.apigee.url}")
  private String profileUrl;
  @Value("${key.public.Weboffer}")
  private String xyzApiKey;

  @Autowired
  @Qualifier("offerRestTemplate")
  private RestTemplate restTemplate;

  public HcsResponse getHotelContent(offerHotelReservation offerHotelReservation, offerHeaders offerHeaders) {
    URI uri;
    HttpHeaders headers = new HttpHeaders();
    headers.set(offerConstants.API_KEY, xyzApiKey);
    String requestedLanguage = offerHeaders.getxyzLanguage();
    headers.set(offerConstants.xyz_TRANSACTION_ID, offerHeaders.getTransactionId());
    if (StringUtils.isEmpty(requestedLanguage)) {
      requestedLanguage = offerConstants.DEFAULT_LANGUAGE;
    }
    headers.set(offerConstants.HEADER_xyz_LANGUAGE, requestedLanguage);
    String hotelMnemonic = offerHotelReservation.getHotelMnemonic();

    if (hotelMnemonic != null) {
      uri = buildUriForHCMWithLanguage(profileUrl, hotelMnemonic);
      LOGGER.info("HCM URL: {}", uri);
    } else {
      throw new IllegalArgumentException("Hotel mnemonic is null");
    }
    ResponseEntity<HcsResponse> responseEntity = null;
    HttpEntity<String> httpEntity = new HttpEntity<>(headers);
    try {
      responseEntity = restTemplate.exchange(uri, HttpMethod.GET, httpEntity, HcsResponse.class);
      if (responseEntity.getStatusCode() == HttpStatus.OK) {
        return Optional.ofNullable(responseEntity)
            .map(ResponseEntity::getBody)
            .orElse(new HcsResponse());
      } else {
        LOGGER.error("Failed to get HCM call, status code: {}", responseEntity.getStatusCode());
        return new HcsResponse();
      }
    } catch (Exception e) {
      LOGGER.error("Exception occurred while getting HCM call", e);
      return null;
    }
  }

  private URI buildUriForHCMWithLanguage(String urlPattern, String hotelCode) {
    StringBuilder queryParam = new StringBuilder().append("policies,profile");
    UriBuilder uriBuilder = UriBuilder.fromUri(urlPattern);
    uriBuilder.queryParam("fieldset", queryParam);
    uriBuilder.resolveTemplate("hotelMnemonic", hotelCode.toUpperCase());
    return uriBuilder.build();
  }
}