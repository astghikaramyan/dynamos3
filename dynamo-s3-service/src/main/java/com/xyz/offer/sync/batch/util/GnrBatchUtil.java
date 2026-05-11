package com.xyz.offer.sync.batch.util;

import java.io.IOException;
import java.util.Optional;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.enterprise.eda.consumer.model.Metadata;
import com.xyz.offer.sync.batch.dynamoDao.offerDynamoBatchDAO;
import com.xyz.offer.sync.batch.service.MessageBatchProcessService;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;
import com.xyz.offer.sync.kafka.model.SyncResMessage;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.util.DecompressEDAUtil;

@Component
public class offerBatchUtil {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerBatchUtil.class);

  @Autowired
  private ObjectMapper offerObjectMapper;

  @Autowired
  private DecompressEDAUtil decompressEDAUtil;

  @Autowired
  private offerDynamoBatchDAO offerDynamoBatchDAO;

  @Autowired
  private MessageBatchProcessService messageBatchProcessService;

  public String processReservations(String edaMessageString) throws IOException {

    EdaMessage edaMessage = null;
    try {
      edaMessage = offerObjectMapper.readValue(edaMessageString, EdaMessage.class);
      String edaDecompressMessage = decompressEDAUtil.decompressEDAMessage(edaMessage.getMessage());
      edaMessage.setMessage(edaDecompressMessage);
      if (isExpected(edaMessage)) {
        SyncResMessage syncResMessage = new SyncResMessage();
        syncResMessage.setMessage(edaMessage);
        messageBatchProcessService.processBatch(syncResMessage);
      }

    } catch (Exception ioEx) {
      LOGGER.error("EDA Message mapping failed  : {} ", ExceptionUtils.getStackTrace(ioEx));
      LOGGER.error("EDA Message mapping failed for edaMessageString: {} ", edaMessageString);
      return edaMessageString + "\n";
    }
    return null;
  }

  private boolean isExpected(EdaMessage edaMessage) {
    final String sourceName = "AHP";
    final String typeName = "synchronizeReservations";
    Metadata metadata = Optional.ofNullable(edaMessage.getMetadata()).orElse(new Metadata());
    String type = metadata.getType();
    String source = metadata.getSource();
    if (typeName.equalsIgnoreCase(type)) {
      return sourceName.equalsIgnoreCase(source);
    }
    return false;
  }

  public boolean isNotDupli(offerReservationId offerReservationId, int imageId) {
    Optional<offerReservation> offerReservationEntity = offerDynamoBatchDAO.findByofferReservationId(offerReservationId);
    if (!offerReservationEntity.isPresent() || offerReservationEntity.get().getIm() < imageId) {
      return true;
    }
    return false;
  }
}
