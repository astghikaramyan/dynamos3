package com.xyz.offer.sync.kafka.eda;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.eda.consumer.EdaMessageHandler;
import com.xyz.enterprise.eda.consumer.KafkaRecordPredicate;
import com.xyz.enterprise.eda.consumer.exception.InvalidBusinessRulesException;
import com.xyz.enterprise.eda.consumer.exception.TemporaryEdaMessageHandlingException;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.offer.sync.kafka.model.SyncResMessage;
import com.xyz.offer.sync.kafka.service.MessageService;

@Component
@Profile("!dev")
public class EdaMessageConsumer implements EdaMessageHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(EdaMessageConsumer.class);

  private DestinationPredicate destinationPredicate;
  private KafkaRecordPredicate kafkaRecordsPredicate;
  private MessageService messageService;

  @Autowired
  public EdaMessageConsumer(DestinationPredicate destinationPredicate,
                            KafkaRecordPredicate kafkaRecordsPredicate,
                            MessageService messageService
  ) {
    this.destinationPredicate = destinationPredicate;
    this.kafkaRecordsPredicate = kafkaRecordsPredicate;
    this.messageService = messageService;

  }

  @Override
  public void handle(EdaMessage edaMessage) throws TemporaryEdaMessageHandlingException {
    LOGGER.debug("Eda message Received {} ", edaMessage);
    if (isExpected(edaMessage)) {
      LOGGER.debug("Synchronize Eda message Received {} ", edaMessage);
      SyncResMessage syncResMessage = new SyncResMessage();
      syncResMessage.setMessage(edaMessage);
      messageService.process(syncResMessage);
    } else {
      LOGGER.info("Message ignored: business rules");
      throw new InvalidBusinessRulesException();
    }
  }

  private boolean isExpected(EdaMessage edaMessage) {
    return destinationPredicate.and(kafkaRecordsPredicate).test(edaMessage);
  }
}
