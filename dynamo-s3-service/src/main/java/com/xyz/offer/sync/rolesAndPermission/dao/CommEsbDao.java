package com.xyz.offer.sync.rolesAndPermission.dao;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.core.UriBuilder;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.cru.model.response.RoomUpgradeEmailStatusReponse;
import com.xyz.offer.sync.cru.model.response.RoomUpgradeEmailSuccessResponse;
import com.xyz.offer.sync.rolesAndPermission.model.request.comm.CommNotificationRequest;
import com.xyz.offer.sync.rolesAndPermission.model.request.comm.RoomUpgrade;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.CRUException;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.searchConstants.ApiHeaders;

@Component
public class CommEsbDao {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(CommEsbDao.class);

  @Autowired
  @Qualifier("commEsbRestTemplate")
  private RestTemplate restTemplate;
  @Value("${comm.esb.notifications.url}")
  private String notificationUrl;
  @Value("${comm.esb.room.upgrade.url}")
  private String roomUpgradeUrl;
  @Value("${comm.esb.room.upgrade.email.status.url}")
  private String roomUpgradeEmailStatusUrl;

  public ResponseEntity sendMemberNotification(RequestMetadata metadata, CommNotificationRequest request) {
    UriBuilder uriBuilder = UriBuilder.fromPath(notificationUrl);
    URI uri = uriBuilder.build();
    HttpHeaders headers = getHeaders(metadata);
    HttpEntity<?> httpEntity = new HttpEntity<>(request, headers);

    try {
      LOGGER.info("Calling Comm ESB member notification. {}", uri);
      return restTemplate.exchange(uri, HttpMethod.POST, httpEntity,
          Object.class);
    } catch (HttpStatusCodeException e) {
      LOGGER.error("Error calling comm esb:", e);
      throw new CRUException(
          prepareError(offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE));
    } catch (Exception e) {
      throw new CRUException(
          prepareError(offerConstants.COMM_ESB_FAILURE_ERROR_CODE, offerConstants.COMM_ESB_FAILURE_ERROR_MESSAGE));
    }
  }

  public ResponseEntity sendRoomUpdate(RequestMetadata metadata, RoomUpgrade request) {
    UriBuilder uriBuilder = UriBuilder.fromPath(roomUpgradeUrl);
    URI uri = uriBuilder.build();
    HttpHeaders headers = getHeaders(metadata);
    HttpEntity<?> httpEntity = new HttpEntity<>(request, headers);

    try {
      LOGGER.info("Calling Comm ESB Room Upgrade, {}", uri);
      return restTemplate.exchange(uri, HttpMethod.POST, httpEntity,
          Object.class);
    } catch (HttpStatusCodeException e) {
      LOGGER.error("Error calling comm esb:", e);
      throw new CRUException(
          prepareError(offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE));
    } catch (Exception e) {
      throw new CRUException(
          prepareError(offerConstants.COMM_ESB_FAILURE_ERROR_CODE, offerConstants.COMM_ESB_FAILURE_ERROR_MESSAGE));
    }
  }

  public RoomUpgradeEmailSuccessResponse fetchRoomUpgradeEmailStatus(RequestMetadata metadata,
      String hotelCode,String confirmationNumber,String confirmationDate) {
    ResponseEntity<RoomUpgradeEmailStatusReponse> emailStatus = null;
    try {
      URI uri;
      if (hotelCode != null && confirmationNumber != null && confirmationDate != null) {
        uri = buildUriForRoomUpgradeEmailStatus(roomUpgradeEmailStatusUrl,
            hotelCode,confirmationNumber,confirmationDate);
      } else {
        throw new IllegalArgumentException("Room Upgrade Email Status request is null");
      }
      HttpHeaders headers = getHeaders(metadata);
      HttpEntity<?> httpEntity = new HttpEntity<>(metadata, headers);
      LOGGER.info("Calling Comm ESB Room Upgrade Email Status , {}", uri);
      emailStatus = restTemplate.exchange(uri, HttpMethod.GET, httpEntity,
          RoomUpgradeEmailStatusReponse.class);
      RoomUpgradeEmailSuccessResponse result = emailStatus.getBody().getSuccessResponse();
      LOGGER.info("Successfully Calling Comm ESB Room Upgrade Email Status {}", result);
      return result;
    } catch (HttpStatusCodeException e) {
      LOGGER.error("Error HttpStatusCodeException comm esb:", e);
    } catch (Exception e) {
      LOGGER.error("Error Exception comm esb:", e);
    }
    return null;
  }

  private HttpHeaders getHeaders(RequestMetadata metadata) {
    HttpHeaders headers = new HttpHeaders();
    headers.add(ApiHeaders.xyz_TX_ID, metadata.getofferHeaders().getTransactionId());
    headers.add(ApiHeaders.xyz_APPLICATION_ID, metadata.getofferHeaders().getApplicationId());
    headers.add(ApiHeaders.xyz_CHANNEL_ID, metadata.getofferHeaders().getChannelId());
    headers.add(ApiHeaders.xyz_REQUESTOR_ID, metadata.getofferHeaders().getRequesterId());
    headers.add(ApiHeaders.CONTENT_TYPE, "application/json");
    String env = System.getenv(offerConstants.ENV);
    if (offerConstants.STG.equalsIgnoreCase(env)) {
      env = offerConstants.NON_PROD;
    }
    if (env == null) {
      env = "xyz-Base-ENV-WEBoffer";
    }
    headers.add(ApiHeaders.xyz_ENVIRONMENT, env);
    return headers;
  }

  private List<Error> prepareError(String errorCode, String message) {
    List<Error> errors = new ArrayList<>();
    errors.add(new Error(errorCode, message));
    return errors;
  }

  private URI buildUriForRoomUpgradeEmailStatus(String urlPattern,String hotelCode,String confirmationNumber,
      String confirmationDate) {
    UriBuilder uriBuilder = UriBuilder.fromUri(urlPattern);
    uriBuilder.queryParam("hotelCode", hotelCode.toUpperCase());
    uriBuilder.queryParam("confirmationNumber", confirmationNumber);
    uriBuilder.queryParam("confirmationDate", confirmationDate);
    return uriBuilder.build();
  }
  
}
