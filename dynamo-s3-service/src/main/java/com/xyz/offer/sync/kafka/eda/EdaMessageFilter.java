package com.xyz.offer.sync.kafka.eda;

import java.util.Map;
import java.util.Objects;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.eda.consumer.KafkaRecordPredicate;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;

@Component
@Profile("!dev")
public class EdaMessageFilter implements KafkaRecordPredicate {
  private static final Logger LOGGER = LoggerFactory.getLogger(EdaMessageFilter.class);

  @Resource
  private Map<String, Class> syncModelTypes;
  
  @Override
  public boolean test(EdaMessage edaMessage) {
    if (Objects.nonNull(edaMessage) && Objects.nonNull(edaMessage.getMetadata())) {
      String type = edaMessage.getMetadata().getType();
      boolean isSupported = syncModelTypes.containsKey(type);
      LOGGER.debug("Checking if message of type '{}' is supported: result - {}", type, isSupported);
      return isSupported;
    }
    return false;
  }
}
