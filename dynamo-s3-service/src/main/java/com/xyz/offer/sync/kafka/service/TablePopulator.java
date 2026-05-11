package com.xyz.offer.sync.kafka.service;

import com.xyz.offer.sync.kafka.common.DynamoTable;
import com.xyz.offer.sync.kafka.model.offerReservation;

public interface TablePopulator {

  String SEP = "#";

  DynamoTable getDynamoTable();

  void processEdaMessage(offerReservation offerReservation);

}
