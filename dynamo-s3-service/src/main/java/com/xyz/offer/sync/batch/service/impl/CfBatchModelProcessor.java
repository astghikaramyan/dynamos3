package com.xyz.offer.sync.batch.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.batch.dynamoDao.offerDynamoBatchDAO;
import com.xyz.offer.sync.batch.util.offerBatchUtil;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;

@Component
public class CfBatchModelProcessor {

  public static final String CF_MODEL_HEADER = "CF";
  public static final String CF_SORT_HEADER = "CFSK";
  public static final String SEP = "#";

  @Autowired
  private offerDynamoBatchDAO offerDynamoBatchDAO;

  @Autowired
  private offerBatchUtil offerBatchUtil;

  public static String buildPk(String cf) {
    return String.join(SEP,
        CF_MODEL_HEADER,
        cf);
  }

  public String getPk(offerReservation offerReservation) {
    return buildPk(offerReservation.getCf());
  }

  public String getSk(offerReservation offerReservation) {
    return String.join(SEP,
        CF_SORT_HEADER,
        offerReservation.getCi()
    );
  }

  public void processEdaMessages(offerReservation offerReservation) {

    offerReservationId offerReservationId = new offerReservationId();
    offerReservationId.setPk(getPk(offerReservation));
    offerReservationId.setSk(getSk(offerReservation));

    offerReservation.setofferReservationId(offerReservationId);
    if (offerBatchUtil.isNotDupli(offerReservationId, offerReservation.getIm())) {
      offerDynamoBatchDAO.save(offerReservation);
    }
  }
}
