package com.xyz.offer.sync.search.dao;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dto.ReservationDto;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;
import com.xyz.offer.sync.search.util.DynamoCommonUtil;
import com.xyz.offer.sync.search.util.offerSearchDto;
import com.xyz.offer.sync.search.util.offerSearchUtil;

@Component
@Profile("!dev")
public class offerSearchDao {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerSearchDao.class);

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  @Autowired
  private offerSearchUtil offerSearchUtil;

  public List<offerHotelReservation> search(offerSearchDto dto, offerReservationRequest offerReservationRequest) {
    String table = dto.getTable();
    if (StringUtils.isNotBlank(table)) {
      Map<String, String> pkFiledMap = dto.getPkFieldMap();
      Map<String, String> skFiledMap = dto.getSkFieldMap();
      Map<String, String> predicateFiledMap = dto.getPredicateFieldMap();
      String pk = null;
      if (pkFiledMap != null && !pkFiledMap.isEmpty()) {
        pk = offerSearchUtil.getPk(table, offerReservationRequest);
      }
      if (StringUtils.isBlank(pk)) {
        return null;
      }
      String pkValue = null;
      if (pk.startsWith(offerConstants.THIRDPARTY_CF_NBR)) {
        pkValue = pk;
      } else {
        pkValue = pk.toUpperCase();
      }
      if (Objects.equals(table, offerConstants.PK_LOY2) && (Objects.nonNull(offerReservationRequest.getCheckInDate())
          || Objects.nonNull(offerReservationRequest.getCheckOutDate()))) {
        predicateFiledMap.put(offerConstants.CHECK_IN_DATE, offerReservationRequest.getCheckInDate());
        predicateFiledMap.put(offerConstants.CHECK_OUT_DATE, offerReservationRequest.getCheckOutDate());
        return searchReservations(table, offerConstants.PK, null, pkValue, null, predicateFiledMap);
      }
      //1. only PK in search Request
      if ((skFiledMap != null && predicateFiledMap != null)
          && (skFiledMap.isEmpty() && predicateFiledMap.isEmpty())) {
        return searchReservationByPK(offerConstants.PK, pkValue);
      }
      //2. only PK and SK in search Request
      if ((skFiledMap != null && predicateFiledMap != null)
          && (!skFiledMap.isEmpty() && predicateFiledMap.isEmpty())) {
        String skValue = offerSearchUtil.getSk(table, offerReservationRequest, skFiledMap).toUpperCase();
        return searchReservationByPKANDSK(table, offerConstants.PK, offerConstants.SK, pkValue, skValue);
      }
      //3. PK , SK and Predicate search Request Received
      if ((skFiledMap != null && predicateFiledMap != null)
          && (!skFiledMap.isEmpty() && !predicateFiledMap.isEmpty())) {
        String skValue = offerSearchUtil.getSk(table, offerReservationRequest, skFiledMap).toUpperCase();
        return searchReservations(table, offerConstants.PK, offerConstants.SK, pkValue, skValue, predicateFiledMap);
      }
      //4. PK and Predicate search Request Received
      if ((skFiledMap != null && predicateFiledMap != null)
          && (skFiledMap.isEmpty() && !predicateFiledMap.isEmpty())) {
        return searchReservations(table, offerConstants.PK, null, pkValue, null, predicateFiledMap);
      }
    }
    return null;
  }

  public void expressionAttributes(Map<String, String> expressionAttributesNames,
                                   Map<String, AttributeValue> expressionAttributeValues,
                                   String pk,
                                   String sk,
                                   String value,
                                   String skValue) {
    String variable = offerConstants.SEP + pk;
    String attributeValue = offerConstants.SEP_VAL + pk;
    String skVariable = offerConstants.SEP + sk;
    String skAttributeValue = offerConstants.SEP_VAL + sk;
    if (StringUtils.isNotBlank(pk)) {
      expressionAttributesNames.put(variable, pk);
      expressionAttributeValues.put(attributeValue, new AttributeValue().withS(value));
    }
    if (StringUtils.isNotBlank(sk)) {
      expressionAttributesNames.put(skVariable, sk);
      expressionAttributeValues.put(skAttributeValue, new AttributeValue().withS(skValue));
    }
  }

  private String getKey(String table) {
    String key = offerConstants.PK_KEY + offerConstants.AND + offerConstants.SK_KEY;

    if (StringUtils.equalsIgnoreCase(table, offerConstants.PK_HOTEL)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_IATA)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_TOK)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_LOY)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_EMAIL)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_CI)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_CO)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_IATA2)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_IATA3)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_IATA4)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_PHONE)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_NAME1)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_NAME2)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_NAME3)
        || StringUtils.equalsIgnoreCase(table, offerConstants.PK_NAME4)) {
      key = offerConstants.PK_KEY + offerConstants.AND + offerConstants.SK_KEY_BEGINS_WITH;
    }
    return key;
  }

  public List<offerHotelReservation> searchReservationByPK(String pk, String value) {
    String key = offerConstants.PK_KEY;
    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
    expressionAttributes(expressionAttributesNames, expressionAttributeValues, pk, null, value, null);
    List<Map<String, AttributeValue>> itemList = null;
    ReservationDto reservationDto = dynamoCommonUtil.createQueryRequest(value, null,
        expressionAttributesNames,
        expressionAttributeValues,
        key,
        offerConstants.SEARCH_STRING);
    if (reservationDto != null) {
      itemList = reservationDto.getMapList();
    }
    List<offerHotelReservation> hotelReservations = null;
    if (itemList != null) {
      hotelReservations = dynamoCommonUtil.getHotelReservations(itemList, offerConstants.SEARCH_STRING);
    }
    return dynamoCommonUtil.removeDupliReservations(hotelReservations);
  }

  public List<offerHotelReservation> searchReservationByPKANDSK(String table, String pk, String sk,
                                                              String value, String skValue) {
    String key = getKey(table);
    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
    expressionAttributes(expressionAttributesNames, expressionAttributeValues, pk, sk, value, skValue);
    List<Map<String, AttributeValue>> itemList = null;
    ReservationDto reservationDto = dynamoCommonUtil.createQueryRequest(value, null,
        expressionAttributesNames,
        expressionAttributeValues,
        key,
        offerConstants.SEARCH_STRING);
    if (reservationDto != null) {
      itemList = reservationDto.getMapList();
    }
    List<offerHotelReservation> hotelReservations = null;
    if (itemList != null) {
      hotelReservations = dynamoCommonUtil.getHotelReservations(itemList, offerConstants.SEARCH_STRING);
    }
    return dynamoCommonUtil.removeDupliReservations(hotelReservations);
  }

  public List<offerHotelReservation> searchReservations(String table, String pk, String sk, String value,
                                                      String skValue, Map<String, String> predicateFiledMap) {
    String key = offerConstants.PK_KEY;
    if (StringUtils.isNotBlank(sk)) {
      key = getKey(table);
    }
    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
    expressionAttributes(expressionAttributesNames, expressionAttributeValues, pk, sk, value, skValue);
    String filterExpression = "";
    for (Map.Entry entrySet : predicateFiledMap.entrySet()) {
      String searchKey = (String) entrySet.getKey();
      String searchValue = (String) entrySet.getValue();
      if (StringUtils.isNotBlank(searchKey) && StringUtils.isNotBlank(searchValue)) {
        filterExpression = dynamoCommonUtil.createFilterExpression(searchKey, searchValue, expressionAttributesNames,
            expressionAttributeValues, filterExpression);
      }
    }
    List<Map<String, AttributeValue>> itemList = null;
    if (StringUtils.isNotBlank(pk)) {
      LOGGER.info("fetch reservation details by QueryRequest {} ", filterExpression);
      ReservationDto reservationDto = dynamoCommonUtil.createQueryRequest(pk,
          filterExpression,
          expressionAttributesNames,
          expressionAttributeValues,
          key,
          offerConstants.SEARCH_STRING);
      if (reservationDto != null) {
        itemList = reservationDto.getMapList();
      }
    }
    List<offerHotelReservation> hotelReservations = null;
    if (itemList != null) {
      hotelReservations = dynamoCommonUtil.getHotelReservations(itemList, offerConstants.SEARCH_STRING);

      //credit card search
      String last4creditCardDigits = predicateFiledMap.get("last4creditcarddigits");
      if (StringUtils.isNotBlank(last4creditCardDigits)) {
        LOGGER.info("Last4DigitsCreditCard Request received and perform post processing ");
        postProcessCreditCardResults(hotelReservations, last4creditCardDigits);
      }
    }
    return dynamoCommonUtil.removeDupliReservations(hotelReservations);
  }

  private void postProcessCreditCardResults(List<offerHotelReservation> hotelReservations, String last4CreditCardDigits) {
    for (Iterator<offerHotelReservation> it = hotelReservations.iterator(); it.hasNext(); ) {
      offerHotelReservation offerHotelReservation = it.next();
      String token = offerHotelReservation.getToken();
      if (StringUtils.isNotBlank(token) && token.length() > 3 && !token.endsWith(last4CreditCardDigits)) {
        LOGGER.info("removed non-token with other digits");
        it.remove();
      }
    }
  }
}