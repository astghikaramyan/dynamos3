package com.xyz.offer.sync.kafka.service;

import com.xyz.offer.sync.kafka.common.SyncResVersion;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.model.SyncResMessage;

public interface SyncResExtractor {
  SyncResVersion getSyncResVersion();

  OfflineRes extractReservationData(SyncResMessage syncResMessage);
}
