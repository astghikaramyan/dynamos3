package com.xyz.offer.sync.kafka.util;

import java.util.Optional;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.dao.offerDynamoDAO;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;

@Component
public class DynamoUtil {
  private static final Logger LOGGER = LoggerFactory.getLogger(DynamoUtil.class);

  @Autowired
  private offerDynamoDAO offerDynamoDAO;

  public offerReservation createEntity(OfflineRes offlineRes) {
    LOGGER.debug("Started preparing the offerReservationEntity");
    offerReservation offerReservation = new offerReservation();
    offerReservation.setCf(isNotNull(offlineRes.getConfirmationNumber()));
    offerReservation.setCd(isNotNull(offlineRes.getCreateDate()));
    offerReservation.setMn(isNotNull(offlineRes.getHotelCode()));
    offerReservation.setIm(offlineRes.getImageId());
    offerReservation.setCi(isNotNull(offlineRes.getCheckInDate()));
    offerReservation.setEm(isNotNull(offlineRes.getEmail()));
    offerReservation.setCo(isNotNull(offlineRes.getCheckOutDate()));
    offerReservation.setGn(isNotNull(offlineRes.getGivenName()));
    offerReservation.setTTL(offlineRes.getTTL());
    offerReservation.setLy(offlineRes.getLoyaltyId());
    offerReservation.setV(offlineRes.getVersion());
    offerReservation.setSn(offlineRes.getSurName());
    offerReservation.setCx(offlineRes.getCancellationNumber());
    offerReservation.setThirdPartyConfirmationNumber(offlineRes.getThirdPartyConfirmationNumber());
    offerReservation.setCc(offlineRes.getToken());
    offerReservation.setIata(offlineRes.getIata());
    offerReservation.setLinkId(offlineRes.getLinkId());
    offerReservation.setLinkType(offlineRes.getLinkType());
    offerReservation.setLast4CreditCardDigits(isNotNull(offlineRes.getLast4CreditCardDigits()));
    offerReservation.setReservationSubType(offlineRes.getReservationSubType());
    offerReservation.setPhone(offlineRes.getPhone());
    offerReservation.setTapAgentId(offlineRes.getTapAgentId());
    offerReservation.setRatePlanCode(isNotNull(offlineRes.getRatePlanCode()));
    LOGGER.debug("offerReservationEntity details {} ", offerReservation);
    return offerReservation;
  }

  private String isNotNull(String value) {
    if (StringUtils.isNotBlank(value)) {
      return value;
    }
    return StringUtils.EMPTY;
  }

  public boolean isNotDupli(offerReservationId offerReservationId, int imageId) {
    Optional<offerReservation> offerReservationEntity = offerDynamoDAO.findByofferReservationId(offerReservationId);
    if (!offerReservationEntity.isPresent() || offerReservationEntity.get().getIm() < imageId) {
      return true;
    }
    return false;
  }

}
