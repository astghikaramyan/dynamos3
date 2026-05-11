package com.xyz.offer.sync.batch.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.batch.dynamoDao.offerDynamoBatchDAO;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;

@Component
public class ResBatchModelProcessor {

  public static final String RES_MODEL_HEADER = "RES";
  public static String RES_SORT_HEADER = "RESSK";
  public static final String SEP = "#";

  @Autowired
  private offerDynamoBatchDAO offerDynamoBatchDAO;

  public static String buildPk(String confirmationNumber) {
    return String.join(SEP,
        RES_MODEL_HEADER,
        confirmationNumber);
  }

  public String getPk(offerReservation offerReservation) {
    return buildPk(offerReservation.getCf());

  }

  public static String buildSk(String createDate, int imageId) {
    return String.join(SEP,
        RES_SORT_HEADER,
        createDate,
        String.format("%05d", imageId)
    );
  }

  public String getSk(offerReservation offerReservation) {
    return buildSk(offerReservation.getCd(), offerReservation.getIm());
  }

  public void processEdaMessages(offerReservation offerReservation) {

    offerReservationId offerReservationId = new offerReservationId();
    offerReservationId.setPk(getPk(offerReservation));
    offerReservationId.setSk(getSk(offerReservation));

    offerReservation.setofferReservationId(offerReservationId);

    offerDynamoBatchDAO.save(offerReservation);
  }
}