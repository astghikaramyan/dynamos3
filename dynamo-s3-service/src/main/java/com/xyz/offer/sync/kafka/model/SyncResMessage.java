package com.xyz.offer.sync.kafka.model;

import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.offer.sync.kafka.common.SyncResVersion;

import lombok.Data;

/**
 * This is a wrapper for the EdaMessage, which calculates the version of the reservation message.
 */
@Data
public class SyncResMessage {
  private EdaMessage message;
  private SyncResVersion version = SyncResVersion.UNKNOWN;

  public void setMessage(EdaMessage message) {
    this.message = message;
    computeReservationVersion();
  }

  private void computeReservationVersion() {
    try {
      EdaMessage message = getMessage();
      //3.0.xyz
      if (message.getMetadata().getVersion().contains("3.0")) {
        setVersion(SyncResVersion.V3);
      } else {
        setVersion(SyncResVersion.V2);
      }
    } catch (Exception e) {
      setVersion(SyncResVersion.UNKNOWN);
    }
  }
}
