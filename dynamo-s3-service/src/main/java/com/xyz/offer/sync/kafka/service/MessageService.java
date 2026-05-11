package com.xyz.offer.sync.kafka.service;

import com.xyz.enterprise.eda.consumer.exception.TemporaryEdaMessageHandlingException;
import com.xyz.offer.sync.kafka.model.SyncResMessage;

public interface MessageService {
  
  void process(SyncResMessage syncResMessage) throws TemporaryEdaMessageHandlingException;
}
