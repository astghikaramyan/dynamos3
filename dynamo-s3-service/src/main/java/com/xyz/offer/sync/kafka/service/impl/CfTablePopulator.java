package com.xyz.offer.sync.kafka.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.common.DynamoTable;
import com.xyz.offer.sync.kafka.dao.offerDynamoDAO;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;
import com.xyz.offer.sync.kafka.service.TablePopulator;
import com.xyz.offer.sync.kafka.util.DynamoUtil;

@Component
public class CfTablePopulator implements TablePopulator {

  public static final String CF_PK_HEADER = "CF";
  public static final String CF_SK_HEADER = "CFSK";
  private static final DynamoTable tableName = DynamoTable.CF;

  @Autowired
  private offerDynamoDAO offerDynamoDAO;

  @Autowired
  private DynamoUtil dynamoUtil;

  public static String buildPk(String cf) {
    return String.join(SEP,
        CF_PK_HEADER,
        cf);
  }

  public String getPk(offerReservation offerReservation) {
    return buildPk(offerReservation.getCf());
  }

  public String getSk(offerReservation offerReservation) {
    return String.join(SEP,
        CF_SK_HEADER,
        offerReservation.getCi()
    );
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
    if (dynamoUtil.isNotDupli(offerReservationId, offerReservation.getIm())) {
      offerDynamoDAO.save(offerReservation);
    }
  }
}
