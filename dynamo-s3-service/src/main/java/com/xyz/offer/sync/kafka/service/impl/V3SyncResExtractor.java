package com.xyz.offer.sync.kafka.service.impl;

import java.io.IOException;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.kafka.common.SyncResVersion;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.exception.MessageProcessException;
import com.xyz.offer.sync.kafka.model.SyncResMessage;
import com.xyz.offer.sync.kafka.service.SyncResExtractor;
import com.xyz.offer.sync.kafka.util.CommonUtil;
import com.xyz.offer.sync.kafka.util.V3ProcessorUtil;

@Component
public class V3SyncResExtractor implements SyncResExtractor {
  private static final Logger LOGGER = LoggerFactory.getLogger(V3SyncResExtractor.class);
  private static final SyncResVersion versionType = SyncResVersion.V3;

  private ObjectMapper mapper;
  private V3ProcessorUtil v3ProcessorUtil;
  private CommonUtil commonUtil;

  @Autowired
  public V3SyncResExtractor(@Qualifier("offerObjectMapper") ObjectMapper mapper,
                            V3ProcessorUtil v3ProcessorUtil, CommonUtil commonUtil) {
    this.mapper = mapper;
    this.v3ProcessorUtil = v3ProcessorUtil;
    this.commonUtil = commonUtil;
  }

  @Override
  public SyncResVersion getSyncResVersion() {
    return versionType;
  }

  @Override
  public OfflineRes extractReservationData(SyncResMessage syncResMessage) {
    String message = syncResMessage.getMessage().getMessage();
    try {
      SynchronizeReservation syncRes;
      try {
        syncRes = mapper.readValue(message, SynchronizeReservation.class);
      } catch (IOException ioEx) {
        LOGGER.error("EDA Message mapping failed for V3 {} ", ExceptionUtils.getStackTrace(ioEx));
        throw new MessageProcessException("EDA Message mapping failed for V3 ", ioEx);
      }
      OfflineRes offlineRes = new OfflineRes();
      offlineRes.setVersion(SyncResVersion.V3.toString());
      v3ProcessorUtil.fetchReservationDetails(syncRes, offlineRes);
      long TTL = commonUtil.calculateTTL(offlineRes.getCheckOutDate());
      LOGGER.debug("calculate TTL for RES_VERSION: = {} and confirmation number: = {} and TTL: = {}",
          SyncResVersion.V3, offlineRes.getConfirmationNumber(), TTL);
      offlineRes.setTTL(TTL);
      LOGGER.debug("confirmation number: {} and HotelCode: {} and version: {}",
          offlineRes.getConfirmationNumber(), offlineRes.getHotelCode(), SyncResVersion.V3);
      return offlineRes;
    } catch (Exception e) {
      LOGGER.error("Exception while processing V3 reservation {} ", ExceptionUtils.getStackTrace(e));
      LOGGER.error("Exception while processing V3 reservation {} ", message);
    }
    return null;
  }
}
