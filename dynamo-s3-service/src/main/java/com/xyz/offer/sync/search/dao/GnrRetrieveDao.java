package com.xyz.offer.sync.search.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dto.ReservationDto;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;
import com.xyz.offer.sync.search.util.DynamoCommonUtil;

@Component
@Profile("!dev")
public class offerRetrieveDao {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerRetrieveDao.class);

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  public List<offerHotelReservation> retrieveReservations(String pk, String confirmationNumber,
                                                        String confirmationDate, String imageId) {
    String filterExpression = null;
    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
    if (StringUtils.isNotBlank(confirmationNumber)) {
      filterExpression = dynamoCommonUtil.getFilterExpression(offerConstants.CONFIRMATION, confirmationNumber,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    if (StringUtils.isNotBlank(confirmationDate)) {
      filterExpression = dynamoCommonUtil.getFilterExpression(offerConstants.CD, confirmationDate,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    if (StringUtils.isNotBlank(imageId)) {
      filterExpression = dynamoCommonUtil.getFilterExpression(offerConstants.IM, imageId,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    ReservationDto queryRequest = dynamoCommonUtil.createQueryRequest(pk,
        filterExpression,
        expressionAttributesNames,
        expressionAttributeValues, null, null);
    if (queryRequest != null) {
      List<Map<String, AttributeValue>> itemList = queryRequest.getMapList();
      return dynamoCommonUtil.getHotelReservations(itemList, offerConstants.RETRIEVE);
    }
    return null;
  }

  public offerHotelReservation retrieve(String pk, String confirmationNumber,
                                      String confirmationDate) {
    try {
      String filterExpression = null;
      Map<String, String> expressionAttributesNames = new HashMap<>();
      Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
      if (StringUtils.isNotBlank(confirmationNumber)) {
        filterExpression = dynamoCommonUtil.getFilterExpression(offerConstants.CONFIRMATION, confirmationNumber,
            expressionAttributesNames,
            expressionAttributeValues,
            filterExpression);
      }
      if (StringUtils.isNotBlank(confirmationDate)) {
        filterExpression = dynamoCommonUtil.getFilterExpression(offerConstants.CD, confirmationDate,
            expressionAttributesNames,
            expressionAttributeValues,
            filterExpression);
      }
      ReservationDto queryRequest = dynamoCommonUtil.createQueryRequest(pk,
          filterExpression,
          expressionAttributesNames,
          expressionAttributeValues, null, null);
      if (queryRequest != null) {
        List<Map<String, AttributeValue>> itemList = queryRequest.getMapList();

        if (itemList != null && !itemList.isEmpty()) {

          return dynamoCommonUtil.getHotelReservations(itemList, offerConstants.SEARCH_STRING).get(0);
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while retrieve reservations {} ", ExceptionUtils.getStackTrace(e));
      return null;
    }
    return null;
  }

  public List<offerHotelReservation> retrieveForPotentialEnrollments(String pk,
                                                                   String startCheckInDate, String endCheckInDate) {
    String filterExpression = null;
    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
    if (StringUtils.isNotBlank(endCheckInDate) && StringUtils.isNotBlank(startCheckInDate)) {
      filterExpression = dynamoCommonUtil.getFilterExpressionForPotentialEnrollment(offerConstants.ATTRIBUTE_CO,
          startCheckInDate,
          endCheckInDate,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    ReservationDto queryRequest = dynamoCommonUtil.createQueryRequestForEnrollment(pk,
        filterExpression,
        expressionAttributesNames,
        expressionAttributeValues);

    if (queryRequest != null) {
      List<Map<String, AttributeValue>> itemList = queryRequest.getMapList();
      return dynamoCommonUtil.getHotelReservations(itemList, null);
    }
    return null;
  }
}