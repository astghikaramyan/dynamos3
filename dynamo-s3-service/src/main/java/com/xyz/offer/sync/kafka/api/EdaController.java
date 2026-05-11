package com.xyz.offer.sync.kafka.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xyz.enterprise.eda.consumer.exception.TemporaryEdaMessageHandlingException;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.offer.sync.kafka.eda.EdaMessageConsumer;

@Profile("local_dev")
@RestController
@RequestMapping(value = "/eda/synchronization")
public class EdaController {

  @Autowired
  private EdaMessageConsumer edaMessageConsumer;

  @PostMapping("/syncevents")
  public String syncKafkaMessage(@RequestBody EdaMessage edaMessage) throws TemporaryEdaMessageHandlingException {
    try {
      edaMessageConsumer.handle(edaMessage);
      return "Success";
    } catch (Exception e) {
      throw new TemporaryEdaMessageHandlingException("Unable to sync the kafka message", e);
    }
  }
}
