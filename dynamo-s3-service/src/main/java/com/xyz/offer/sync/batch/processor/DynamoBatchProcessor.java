package com.xyz.offer.sync.batch.processor;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.batch.service.impl.CfBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.CxBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.EmailBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.HotelBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.IATABatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.LoyaltyBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.ResBatchModelProcessor;
import com.xyz.offer.sync.batch.service.impl.ThirdPartyBatchConfirmationModelProcessor;
import com.xyz.offer.sync.batch.service.impl.TokenBatchModelProcessor;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.util.DynamoUtil;

@Component
public class DynamoBatchProcessor {

  @Autowired
  private DynamoUtil dynamoUtil;

  @Autowired
  private CfBatchModelProcessor cfBatchModelProcessor;

  @Autowired
  private CxBatchModelProcessor cxBatchModelProcessor;

  @Autowired
  private EmailBatchModelProcessor emailBatchModelProcessor;

  @Autowired
  private HotelBatchModelProcessor hotelBatchModelProcessor;

  @Autowired
  private IATABatchModelProcessor iataBatchModelProcessor;

  @Autowired
  private LoyaltyBatchModelProcessor loyaltyBatchModelProcessor;

  @Autowired
  private ResBatchModelProcessor resBatchModelProcessor;

  @Autowired
  private ThirdPartyBatchConfirmationModelProcessor thirdPartyBatchConfirmationModelProcessor;

  @Autowired
  private TokenBatchModelProcessor tokenBatchModelProcessor;

  public void saveBatchMessageInDynamo(OfflineRes offlineRes) {
    offerReservation entity = dynamoUtil.createEntity(offlineRes);
    resBatchModelProcessor.processEdaMessages(entity);
    cfBatchModelProcessor.processEdaMessages(entity);
    hotelBatchModelProcessor.processEdaMessages(entity);
    if (StringUtils.isNotBlank(offlineRes.getIata())) {
      iataBatchModelProcessor.processEdaMessages(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getCancellationNumber())) {
      cxBatchModelProcessor.processEdaMessages(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getThirdPartyConfirmationNumber())) {
      thirdPartyBatchConfirmationModelProcessor.processEdaMessages(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getEmail())) {
      emailBatchModelProcessor.processEdaMessages(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getLoyaltyId())) {
      loyaltyBatchModelProcessor.processEdaMessages(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getToken())) {
      tokenBatchModelProcessor.processEdaMessages(entity);
    }
  }
}