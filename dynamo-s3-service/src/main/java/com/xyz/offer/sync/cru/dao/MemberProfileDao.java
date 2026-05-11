package com.xyz.offer.sync.cru.dao;

import java.net.URI;
import java.util.Base64;

import javax.ws.rs.core.UriBuilder;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.xyz.offer.sync.cru.common.AuthenticationToken;
import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.cru.model.response.MemberProfileSummary;
import com.xyz.offer.sync.search.constant.offerConstants;

@Component
public class MemberProfileDao {
  private static final Logger LOGGER = LoggerFactory.getLogger(MemberProfileDao.class);

  @Autowired
  @Qualifier("offerRestTemplate")
  private RestTemplate restTemplate;

  @Value("${member.client.token.generate.url}")
  private String authenticationTokenPath;
  @Value("${key.public.Weboffer}")
  private String apigeeApiKey;
  @Value("${key.secret.Weboffer}")
  private String apigeeAuth;
  @Value("${member.profile.summary.url}")
  private String memberProfilePath;

  public MemberProfileSummary retrieveMemberProfile(String membershipId, RequestMetadata requestMetadata) {
    try {
      URI uri;
      if (membershipId != null) {
        uri = buildUriForMemberProfileRequest(memberProfilePath, membershipId);
      } else {
        throw new IllegalArgumentException("MembershipId is null");
      }
      HttpEntity<String> httpEntity = buildMemberProfileRequest(getClientToken(requestMetadata)
          .getAccessToken(), requestMetadata);

      ResponseEntity<MemberProfileSummary> memberResponse = restTemplate.exchange(uri, HttpMethod.GET,
          httpEntity, MemberProfileSummary.class);
      return memberResponse.getBody();
    } catch (RestClientException e) {
      LOGGER.error("Member profile call failed. Couldn't retrieve member details: ", e);
      return null;
    }
  }

  private URI buildUriForMemberProfileRequest(String urlPattern, String membershipId) {
    UriBuilder uriBuilder = UriBuilder.fromUri(urlPattern);
    uriBuilder.resolveTemplate("loyaltyId", membershipId);
    return uriBuilder.build();
  }

  private URI buildUriForClientToken(String urlPattern) {
    UriBuilder uriBuilder = UriBuilder.fromUri(urlPattern);
    return uriBuilder.build();
  }

  private HttpEntity buildMemberProfileRequest(String clientToken,
                                               RequestMetadata requestMetadata) {
    HttpHeaders headers = new HttpHeaders();
    headers.add(offerConstants.API_KEY, apigeeApiKey);
    headers.add(offerConstants.xyz_TRANSACTION_ID, requestMetadata.getofferHeaders().getTransactionId());
    if (StringUtils.isNotEmpty(clientToken)) {
      headers.set(offerConstants.xyz_CLIENT_TOKEN, clientToken);
    }
    return new HttpEntity(headers);
  }

  private AuthenticationToken getClientToken(RequestMetadata requestMetadata) {
    try {
      URI targetUrl = buildUriForClientToken(authenticationTokenPath);

      HttpEntity<String> httpEntity = buildAuthenticationTokenHeader(requestMetadata);
      LOGGER.debug("Apigee proxy external authentication token service URL = {}", targetUrl);
      AuthenticationToken clientToken = restTemplate
          .exchange(targetUrl, HttpMethod.POST, httpEntity,
              AuthenticationToken.class).getBody();

      LOGGER.info("Apigee proxy external authentication token service response = {}", clientToken);
      return clientToken;

    } catch (RestClientException e) {
      LOGGER.error("Apigee token call failed. Couldn't retrieve token details", e);
      throw e;
    }
  }

  private HttpEntity<String> buildAuthenticationTokenHeader(RequestMetadata requestMetadata) {
    HttpHeaders headers = new HttpHeaders();
    String auth = apigeeApiKey + ":" + apigeeAuth;
    String authHeader = "Basic " + Base64.getEncoder().encodeToString(auth.getBytes());
    headers.add(offerConstants.API_KEY, apigeeApiKey);
    headers.set(offerConstants.AUTHORIZATION, authHeader);
    headers.add(offerConstants.xyz_TRANSACTION_ID, requestMetadata.getofferHeaders().getTransactionId());
    HttpEntity<String> httpEntity = new HttpEntity<>(headers);
    // Log the headers
    headers.forEach((key, value) -> LOGGER.info("Header '{}' = {}", key, value));

    return httpEntity;
  }
}
