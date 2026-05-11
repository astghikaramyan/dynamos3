package com.xyz.offer.sync.kafka.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.common.DynamoTable;
import com.xyz.offer.sync.kafka.dao.offerDynamoDAO;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;
import com.xyz.offer.sync.kafka.service.TablePopulator;

@Component
public class ResTablePopulator implements TablePopulator {

  public static final String RES_PK_HEADER = "RES";
  public static final String RES_SK_HEADER = "RESSK";
  private static final DynamoTable tableName = DynamoTable.RES;
  @Autowired
  private offerDynamoDAO offerDynamoDAO;

  public static String buildPk(String confirmationNumber) {
    return String.join(SEP,
        RES_PK_HEADER,
        confirmationNumber);
  }

  public String getPk(offerReservation offerReservation) {
    return buildPk(offerReservation.getCf());

  }

  public static String buildSk(String createDate, int imageId) {
    return String.join(SEP,
        RES_SK_HEADER,
        createDate,
        String.format("%05d", imageId)
    );
  }

  public String getSk(offerReservation offerReservation) {
    return buildSk(offerReservation.getCd(), offerReservation.getIm());
  }

  @Override
  public DynamoTable getDynamoTable() {
    return tableName;
  }

  public void processEdaMessage(offerReservation offerReservation) {

    offerReservationId offerReservationId = new offerReservationId();
    offerReservationId.setPk(getPk(offerReservation));
    offerReservationId.setSk(getSk(offerReservation));

    offerReservation.setofferReservationId(offerReservationId);

    offerDynamoDAO.save(offerReservation);
  }
}