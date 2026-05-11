package com.xyz.offer.sync.search.model.request;

import org.springframework.stereotype.Component;

import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Data
@NoArgsConstructor
public class offerHeaders {

  private String transactionId;
  private String channelId;
  private String requesterId;
  private String applicationId;
  private String userId;
  private String xyzVirtualized;
  private String xyzPingToken;
  private String xyzUserRole;
  private String xyzLanguage;
  private String payLoad;
  private String xyzGigyaJwt;
}
