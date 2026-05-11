package com.xyz.offer.sync.kafka.service;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.common.DynamoTable;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.util.DynamoUtil;
import com.xyz.offer.sync.kafka.util.TablePopulatorFactory;

@Component
public class DynamoDbPopulator {
  private static final Logger LOGGER = LoggerFactory.getLogger(DynamoDbPopulator.class);
  @Autowired
  private DynamoUtil dynamoUtil;

  @Autowired
  private TablePopulatorFactory tablePopulatorFactory;

  public void saveEdaMessageInDynamo(OfflineRes offlineRes) {
    offerReservation entity = dynamoUtil.createEntity(offlineRes);
    tablePopulatorFactory.getTablePopulator(DynamoTable.RES).processEdaMessage(entity);
    tablePopulatorFactory.getTablePopulator(DynamoTable.CF).processEdaMessage(entity);
    tablePopulatorFactory.getTablePopulator(DynamoTable.HOTEL).processEdaMessage(entity);
    if (StringUtils.isNotBlank(offlineRes.getIata())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.IATA).processEdaMessage(entity);
      if (StringUtils.isNotBlank(offlineRes.getToken())) {
        // need iata + token to be present
        tablePopulatorFactory.getTablePopulator(DynamoTable.IATA2).processEdaMessage(entity);
      }
      if (StringUtils.isNotBlank(offlineRes.getSurName())) {
        if (StringUtils.isNotBlank(offlineRes.getGivenName())) {
          // need iata + surname + givenname to be present
          tablePopulatorFactory.getTablePopulator(DynamoTable.IATA3).processEdaMessage(entity);
        }
        // need iata + surname to be present
        tablePopulatorFactory.getTablePopulator(DynamoTable.IATA4).processEdaMessage(entity);
      }
    }
    if (StringUtils.isNotBlank(offlineRes.getCancellationNumber())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.CX).processEdaMessage(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getThirdPartyConfirmationNumber())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.THIRD).processEdaMessage(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getEmail())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.EMAIL).processEdaMessage(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getLoyaltyId())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.LOYALTY).processEdaMessage(entity);
    }
    if (StringUtils.isNotBlank(offlineRes.getToken())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.TOKEN).processEdaMessage(entity);
      // need ci and token to be present
      tablePopulatorFactory.getTablePopulator(DynamoTable.CI).processEdaMessage(entity);
      // need co and token to be present
      tablePopulatorFactory.getTablePopulator(DynamoTable.CO).processEdaMessage(entity);
    }
    LOGGER.debug("LinkId is {}", offlineRes.getLinkId());
    if (StringUtils.isNotBlank(offlineRes.getLinkId())) {
      LOGGER.debug("LinkId is present in the message invoking processEdaMessage for link table");
      tablePopulatorFactory.getTablePopulator(DynamoTable.LINK).processEdaMessage(entity);

    }
    if (StringUtils.isNotBlank(offlineRes.getPhone())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.PHONE).processEdaMessage(entity);
    }

    // NAME1: lastName + firstName + CO
    if (StringUtils.isNotBlank(offlineRes.getSurName())
            && StringUtils.isNotBlank(offlineRes.getGivenName())
            && StringUtils.isNotBlank(offlineRes.getCheckOutDate())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.NAME1).processEdaMessage(entity);
    }

    // NAME2: lastName + firstName + CI
    // Also reused for lastName + firstName + CI + CO (SK will have both CI/CO)
    if (StringUtils.isNotBlank(offlineRes.getSurName())
            && StringUtils.isNotBlank(offlineRes.getGivenName())
            && StringUtils.isNotBlank(offlineRes.getCheckInDate())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.NAME2).processEdaMessage(entity);
    }

    // NAME3: lastName + firstName + HOTEL
    if (StringUtils.isNotBlank(offlineRes.getSurName())
            && StringUtils.isNotBlank(offlineRes.getGivenName())
            && StringUtils.isNotBlank(offlineRes.getHotelCode())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.NAME3).processEdaMessage(entity);
    }

    // NAME4: lastName + firstName + last4 of credit card
    if (StringUtils.isNotBlank(offlineRes.getSurName())
            && StringUtils.isNotBlank(offlineRes.getGivenName())
            && StringUtils.isNotBlank(offlineRes.getLast4CreditCardDigits())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.NAME4).processEdaMessage(entity);
    }

    if (StringUtils.isNotBlank(offlineRes.getTapAgentId())) {
      tablePopulatorFactory.getTablePopulator(DynamoTable.TAPAGENT).processEdaMessage(entity);
    }
  }
}