package com.xyz.offer.sync.rolesAndPermission.dao;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.naming.CommunicationException;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.xyz.offer.sync.rolesAndPermission.model.OpenIDResponse;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.searchConstants.ApiHeaders;

@Component
public class UserInfoOpenIdDAO {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(UserInfoOpenIdDAO.class);

  @Autowired
  @Qualifier("offerRestTemplate")
  private RestTemplate restTemplate;
  @Value("${userinfo.openid.url}")
  private String userinfoOpenidUrl;
  private String xyzPingToken;

  public OpenIDResponse retrieveUserRoles(String xyzPingToken) {

    LOGGER.info("Fetching permissions for user: {}", xyzPingToken);
    setxyzPingToken(xyzPingToken);
    UriBuilder uriBuilder = UriBuilder.fromPath(userinfoOpenidUrl);
    URI uri = uriBuilder.build();
    HttpHeaders headers = getHeaders();
    HttpEntity<?> httpEntity = new HttpEntity<>(headers);
    ResponseEntity<OpenIDResponse> responseEntity = null;

    try {
      LOGGER.info("Calling UserInfoOpenIdDAO.retrieveUserRoles");
      responseEntity = restTemplate.exchange(uri, HttpMethod.GET, httpEntity,
          OpenIDResponse.class);
    } catch (HttpClientErrorException e) {
      LOGGER.error("Client Error calling userInfo.openid endpoint", e.getMessage());
      handleError(e);
    } catch (HttpServerErrorException | ResourceAccessException e) {
      LOGGER.error("Server Error  calling userInfo.openid endpoint", e.getMessage());
      handleError(e);
    } catch (Exception e) {
      LOGGER.error("Exception calling userInfo.openid endpoint services ", e.getMessage());
      handleError(e);
    }
    return Optional.ofNullable(responseEntity)
        .map(ResponseEntity::getBody)
        .orElse(new OpenIDResponse());
  }

  private List<Error> prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
    return errors;
  }

  private void handleError(Exception e) {
    List<Error> errors = new ArrayList<>();
    if ((e instanceof HttpServerErrorException && ((HttpServerErrorException) e).getStatusCode().is5xxServerError())
        || e instanceof CommunicationException || e instanceof ResourceAccessException) {

      throw new ValidationException(prepareError(errors, offerConstants.USER_INFO_CONNECTION_ERROR_CODE,
          offerConstants.USER_INFO_CONNECTION_ERROR_MESSAGE));
    } else if (e instanceof HttpClientErrorException
        && ((HttpClientErrorException) e).getStatusCode().is4xxClientError()) {
      throw new ValidationException(prepareError(errors, offerConstants.USER_INFO_INVALID_ROLE_ERROR_CODE,
          offerConstants.USER_INFO_INVALID_ROLE_ERROR_MESSAGE));

    } else {
      throw new ValidationException(prepareError(errors, "Unknown Error", "Unknown Error"));
    }
  }

  private HttpHeaders getHeaders() {
    HttpHeaders headers = new HttpHeaders();
    setBearerAuth(headers, getxyzPingToken());
    return headers;
  }

  private void setBearerAuth(HttpHeaders headers, String token) {
    headers.add(ApiHeaders.AUTHORIZATION, "Bearer " + token);
  }

  public String getxyzPingToken() {
    return xyzPingToken;
  }

  public void setxyzPingToken(String xyzPingToken) {
    this.xyzPingToken = xyzPingToken;
  }
}
