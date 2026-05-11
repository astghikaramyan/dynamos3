package com.xyz.offer.sync.batch.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.batch.dynamoDao.offerDynamoBatchDAO;
import com.xyz.offer.sync.batch.util.offerBatchUtil;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;

@Component
public class TokenBatchModelProcessor {
  public static final String TOKEN_MODEL_HEADER = "TOK";
  public static final String TOKEN_SORT_HEADER = "TOKSK";
  public static final String SEP = "#";

  @Autowired
  private offerDynamoBatchDAO offerDynamoBatchDAO;
  @Autowired
  private offerBatchUtil offerBatchUtil;

  public static String buildPk(String token) {
    return String.join(SEP,
        TOKEN_MODEL_HEADER,
        token);
  }

  public String getPk(offerReservation offerReservation) {
    String creditCard = offerReservation.getCc();
    return buildPk(creditCard);
  }

  public String getSk(offerReservation offerReservation) {
    return String.join(SEP,
        TOKEN_SORT_HEADER,
        offerReservation.getCi(),
        offerReservation.getCf(),
        offerReservation.getCd()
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
