package com.xyz.offer.sync.batch.service;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.offer.sync.batch.processor.DynamoBatchProcessor;
import com.xyz.offer.sync.kafka.common.SyncResVersion;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.exception.MessageProcessException;
import com.xyz.offer.sync.kafka.model.SyncResMessage;
import com.xyz.offer.sync.kafka.util.EdaCompressDecompressUtil;
import com.xyz.offer.sync.kafka.util.SyncResExtractorFactory;

@Component
public class MessageBatchProcessService {

  private static final Logger LOGGER = LoggerFactory.getLogger(MessageBatchProcessService.class);

  @Autowired
  private SyncResExtractorFactory syncResExtractorFactory;
  @Autowired
  private DynamoBatchProcessor dynamoBatchProcessor;
  @Autowired
  private EdaCompressDecompressUtil edaCompressDecompressUtil;
  @Autowired
  private S3BatchService s3BatchService;

  public void processBatch(SyncResMessage SyncResMessage) {
    LOGGER.debug("EDA Process Batch started");
    String message = SyncResMessage.getMessage().getMessage();
    if (StringUtils.isEmpty(message)) {
      throw new MessageProcessException("Empty EDA Message received from Batch ");
    }
    /*
     Step:1 Identify the reservation is belongs to V2 or V3
     */
    computeReservationVersion(SyncResMessage);
    /*
     Step:2  Create Separate Processor for V2 and V3.
     */
    LOGGER.debug("Synchronize Batch Reservation Version {} ", SyncResMessage.getVersion());
    OfflineRes offlineRes = syncResExtractorFactory.getSyncResExtractor(SyncResMessage.getVersion())
        .extractReservationData(SyncResMessage);
    if (offlineRes != null) {
      LOGGER.debug("EDA Batch Message process to Dynamo and S3 started");
      try {
        //saving to Dynamo db
        dynamoBatchProcessor.saveBatchMessageInDynamo(offlineRes);
        String compressedEdaMessage = edaCompressDecompressUtil.compress(SyncResMessage.getMessage());
        //compressing and saving to S3
        if (StringUtils.isNotBlank(compressedEdaMessage) && isValid(offlineRes)) {
          s3BatchService.put(offlineRes.getConfirmationNumber(), offlineRes.getCreateDate(),
              offlineRes.getImageId(), compressedEdaMessage);
          LOGGER.debug("EDA Batch Message process to Dynamo and S3 Completed");
        }
      } catch (Exception e) {
        LOGGER.error("Exception while processing the Eda Batch message to Dynamo or S3 Client {} ",
            ExceptionUtils.getStackTrace(e));
      }
    }
    LOGGER.debug("EDA Process Batch completed");
  }

  private void computeReservationVersion(SyncResMessage SyncResMessage) {
    try {
      EdaMessage message = SyncResMessage.getMessage();
      //3.0.xyz
      if (message.getMetadata().getVersion().contains("3.0")) {
        SyncResMessage.setVersion(SyncResVersion.V3);
      } else {
        SyncResMessage.setVersion(SyncResVersion.V2);
      }
    } catch (Exception e) {
      SyncResMessage.setVersion(SyncResVersion.UNKNOWN);
    }
  }

  private boolean isValid(OfflineRes offlineRes) {
    if (null != offlineRes.getConfirmationNumber() && null != offlineRes.getCreateDate()) {
      return true;
    }
    return false;
  }
}
