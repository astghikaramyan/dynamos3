package com.xyz.offer.sync.search.util;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.QueryRequest;
import com.amazonaws.services.dynamodbv2.model.QueryResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dto.ReservationDto;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;

@Component
@Profile("!dev")
public class DynamoCommonUtil {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(DynamoCommonUtil.class);

  @Autowired
  private AmazonDynamoDB amazonDynamoDB;

  @Autowired
  private DynamoDBMapperConfig dynamoDBMapperConfig;

  @Autowired
  private S3CommonUtil s3CommonUtil;

  @Autowired
  private ObjectMapper offerObjectMapper;

  public ReservationDto createQueryRequest(String pk, String filterExpression,
                                           Map<String, String> expressionAttributesNames,
                                           Map<String, AttributeValue> expressionAttributeValues,
                                           String key, String name) {

    String tableName = dynamoDBMapperConfig.getTableNameOverride().getTableName();
    List<Map<String, AttributeValue>> itemList = new ArrayList<>();
    LOGGER.debug("fetch reservation details by QueryRequest {} ", filterExpression);
    if (StringUtils.equalsIgnoreCase(name, offerConstants.SEARCH_STRING)) {
      return itemListBySearchQuery(filterExpression, key,
          expressionAttributesNames,
          expressionAttributeValues,
          tableName);
    } else {
      /**
       * For local use this
       */
      /*expressionAttributesNames.put("#PK", "PK");
      expressionAttributeValues.put(":PK", new AttributeValue().withS(pk));*/

      /**
       *  For Non-local use this
       */
      expressionAttributesNames.put("#pk", "pk");
      expressionAttributeValues.put(":pk", new AttributeValue().withS(pk));
      QueryRequest queryRequest = new QueryRequest()
          .withTableName(tableName)
          /**
           * For local use this
           */
          //.withKeyConditionExpression("#PK = :PK")
          /**
           *  For Non-local use this
           */
          .withKeyConditionExpression("#pk = :pk")
          .withFilterExpression(filterExpression)
          .withScanIndexForward(false)
          .withExpressionAttributeNames(expressionAttributesNames)
          .withExpressionAttributeValues(expressionAttributeValues);
      LOGGER.debug("queryRequest {} ", queryRequest);
      return itemListByQuery(queryRequest);
    }
  }

  public ReservationDto createQueryRequestForEnrollment(String key,
                                                        String filterExpression,
                                                        Map<String, String> expressionAttributesNames,
                                                        Map<String, AttributeValue> expressionAttributeValues) {
    Map<String, AttributeValue> lastKey = null;
    ReservationDto reservationDto = new ReservationDto();
    List<Map<String, AttributeValue>> items = new ArrayList<>();
    String tableName = dynamoDBMapperConfig.getTableNameOverride().getTableName();
    try {
      do {
        expressionAttributesNames.put("#pk", "pk");
        expressionAttributeValues.put(":pk", new AttributeValue().withS(key));
        QueryRequest queryRequest = new QueryRequest()
            .withTableName(tableName)
            .withKeyConditionExpression("#pk = :pk")
            .withFilterExpression(filterExpression)
            .withExpressionAttributeNames(expressionAttributesNames)
            .withExpressionAttributeValues(expressionAttributeValues)
            .withExclusiveStartKey(lastKey)
            .withSelect("ALL_ATTRIBUTES");
        LOGGER.info("Query Request for search API {} ", queryRequest);
        QueryResult result = amazonDynamoDB.query(queryRequest);
        lastKey = result.getLastEvaluatedKey();
        int resultCount = result.getCount();
        items.addAll(result.getItems());
        LOGGER.info("Search request resultCount {} and scannedCount {} ", resultCount, result.getScannedCount());
      } while (lastKey != null);
    } catch (Exception e) {
      LOGGER.error("Exception while retrieving the reservation details using QueryRequest {} ",
          ExceptionUtils.getStackTrace(e));
      return null;
    }
    reservationDto.setMapList(items);
    return reservationDto;
  }

  public ReservationDto itemListBySearchQuery(String queryFilter,
                                              String key,
                                              Map<String, String> expressionAttributesNames,
                                              Map<String, AttributeValue> expressionAttributeValues,
                                              String tableName) {
    Integer limit = 10000;
    Integer count = 0;
    Integer maxCount = 1000;
    Map<String, AttributeValue> lastKey = null;
    ReservationDto reservationDto = new ReservationDto();
    List<Map<String, AttributeValue>> items = new ArrayList<>();
    int resultCount = 0;

    QueryResult result = null;
    try {
      do {
        QueryRequest queryRequest = new QueryRequest()
            .withTableName(tableName)
            .withKeyConditionExpression(key)
            .withFilterExpression(queryFilter)
            .withExpressionAttributeNames(expressionAttributesNames)
            .withExpressionAttributeValues(expressionAttributeValues)
            .withLimit(limit)
            .withExclusiveStartKey(lastKey)
            .withScanIndexForward(true);
        LOGGER.info("Query Request for search API {} ", queryRequest);
        result = amazonDynamoDB.query(queryRequest);
        lastKey = result.getLastEvaluatedKey();
        resultCount = result.getCount();
        count = count + resultCount;
        if (null != result) {
          items.addAll(result.getItems());
        }
        if (count >= maxCount) {
          lastKey = null;
        }
        LOGGER.info("Search request resultCount {} and scannedCount {} ", resultCount, result.getScannedCount());
      } while (lastKey != null);
    } catch (Exception e) {
      LOGGER.error("Exception while retrieving the reservation details using QueryRequest {} ",
          ExceptionUtils.getStackTrace(e));
      return null;
    }
    if (items != null) {
      reservationDto.setMapList(items);
    }

    return reservationDto;
  }

  public ReservationDto itemListByQuery(QueryRequest queryRequest) {

    ReservationDto reservationDto = new ReservationDto();
    List<Map<String, AttributeValue>> items = new ArrayList<>();
    Map<String, AttributeValue> lastKey = null;
    try {
      do {
        QueryResult queryResult = amazonDynamoDB.query(queryRequest);
        if (null != queryResult) {
          List<Map<String, AttributeValue>> results = queryResult.getItems();
          items.addAll(results);
          lastKey = queryResult.getLastEvaluatedKey();
        }
      } while (lastKey != null);
    } catch (Exception e) {
      LOGGER.error("Exception while retrieving the reservation details using QueryRequest {} ",
          ExceptionUtils.getStackTrace(e));
      return null;
    }
    reservationDto.setMapList(items);
    return reservationDto;
  }

  public RolePermissions createQueryRequestForPermissions(String key,
                                                          Map<String, String> expressionAttributesNames,
                                                          Map<String, AttributeValue> expressionAttributeValues) {
    Map<String, AttributeValue> lastKey = null;
    List<Map<String, AttributeValue>> items = new ArrayList<>();
    String tableName = dynamoDBMapperConfig.getTableNameOverride().getTableName();
    RolePermissions rolePermissions = new RolePermissions();
    ;
    try {
      do {
        expressionAttributesNames.put("#pk", "pk");
        expressionAttributeValues.put(":pk", new AttributeValue().withS(key));

        QueryRequest queryRequest = new QueryRequest()
            .withTableName(tableName)
            .withKeyConditionExpression("#pk = :pk")
            .withExpressionAttributeNames(expressionAttributesNames)
            .withExpressionAttributeValues(expressionAttributeValues);

        LOGGER.info("Query Request for Permission API {} ", queryRequest);
        QueryResult result = amazonDynamoDB.query(queryRequest);

        List<RolePermission> rolePermissionList = new ArrayList<>();
        result.getItems().forEach(item -> {
          try {
            RolePermission rolePermission = offerObjectMapper.readValue(item.get("permission").getS(), RolePermission.class);
            rolePermissions.add(rolePermission);
          } catch (IOException e) {
            e.printStackTrace();
          }
        });
        lastKey = result.getLastEvaluatedKey();
        int resultCount = result.getCount();
        items.addAll(result.getItems());
        LOGGER.info("Permission request resultCount {} and scannedCount {} ", resultCount, result.getScannedCount());
      } while (lastKey != null);
    } catch (Exception e) {
      LOGGER.error("Exception while retrieving the permission details using QueryRequest {} ",
          ExceptionUtils.getStackTrace(e));
      return null;
    }
    return rolePermissions;
  }

  public RolePermissions createQueryRequestForPermissionsForId(String key, String id,
                                                               Map<String, String> expressionAttributesNames,
                                                               Map<String, AttributeValue> expressionAttributeValues) {
    Map<String, AttributeValue> lastKey = null;
    List<Map<String, AttributeValue>> items = new ArrayList<>();
    String tableName = dynamoDBMapperConfig.getTableNameOverride().getTableName();
    RolePermissions rolePermissions = new RolePermissions();
    ;
    try {
      do {
        expressionAttributesNames.put("#pk", "pk");
        expressionAttributeValues.put(":pk", new AttributeValue().withS(key));
        expressionAttributesNames.put("#sk", "sk");
        expressionAttributeValues.put(":sk", new AttributeValue().withS(id));

        QueryRequest queryRequest = new QueryRequest()
            .withTableName(tableName)
            .withKeyConditionExpression("#pk = :pk AND #sk = :sk")
            .withExpressionAttributeNames(expressionAttributesNames)
            .withExpressionAttributeValues(expressionAttributeValues);

        LOGGER.info("Query Request for retrieving the permission API {} ", queryRequest);
        QueryResult result = amazonDynamoDB.query(queryRequest);
        LOGGER.info("Query Result for retrieving the permission API result {} ", result);
        result.getItems().forEach(item -> {
          try {
            RolePermission rolePermission = offerObjectMapper.readValue(item.get("permission").getS(), RolePermission.class);
            rolePermissions.add(rolePermission);
          } catch (IOException e) {
            e.printStackTrace();
          }
        });
        lastKey = result.getLastEvaluatedKey();
        int resultCount = result.getCount();
        items.addAll(result.getItems());
        LOGGER.info("Permission request resultCount {} and scannedCount {} for retrieve ",
            resultCount, result.getScannedCount());
      } while (lastKey != null);
    } catch (Exception e) {
      LOGGER.error("Exception while retrieving the permission details using QueryRequest {} ",
          ExceptionUtils.getStackTrace(e));
      return null;
    }
    return rolePermissions;
  }

  public String filterSurName(String attributeName,
                              String surName,
                              String filterExpression,
                              Map<String, String> expressionAttributesNames,
                              Map<String, AttributeValue> expressionAttributeValues) {
    surName = surName.toLowerCase();
    String variable = offerConstants.SEP + attributeName;
    String value = offerConstants.SEP_VAL + attributeName;
    String and = offerConstants.AND;
    char first = surName.charAt(0);
    surName = surName.replaceAll(offerConstants.PERCENT, "");
    expressionAttributesNames.put(variable, attributeName);
    expressionAttributeValues.put(value, new AttributeValue().withS(surName));
    if (first == '%') {
      if (StringUtils.isNotBlank(filterExpression)) {
        filterExpression = filterExpression + and + offerConstants.CONTAINS;
      } else {
        filterExpression = offerConstants.CONTAINS;
      }
    } else {
      if (StringUtils.isNotBlank(filterExpression)) {
        filterExpression = filterExpression + and + offerConstants.BEGINS_WITH;
      } else {
        filterExpression = offerConstants.BEGINS_WITH;
      }
    }
    return filterExpression;
  }

  public String filterCC(String attributeName,
                         String cc,
                         String filterExpression,
                         Map<String, String> expressionAttributesNames,
                         Map<String, AttributeValue> expressionAttributeValues) {
    cc = cc.toLowerCase();
    String variable = offerConstants.SEP + attributeName;
    String value = offerConstants.SEP_VAL + attributeName;
    String and = offerConstants.AND;
    expressionAttributesNames.put(variable, attributeName);
    expressionAttributeValues.put(value, new AttributeValue().withS(cc));
    if (StringUtils.isNotBlank(filterExpression)) {
      filterExpression = filterExpression + and + offerConstants.CONTAINS_CC_CC;
    } else {
      filterExpression = offerConstants.CONTAINS_CC_CC;
    }
    return filterExpression;
  }

  public String getDateFilterExpression(String attributeName,
                                        String attributeValue,
                                        Map<String, String> expressionAttributesNames,
                                        Map<String, AttributeValue> expressionAttributeValues,
                                        String filterExpression) {
    String variable = offerConstants.SEP + attributeName;
    String value = offerConstants.SEP_VAL + attributeName;
    String and = offerConstants.AND;
    String greaterExpression = variable + offerConstants.GREATER_EQUAL + value;
    String lessThanExpression = variable + offerConstants.LESS_THAN_EQUAL + value;
    expressionAttributesNames.put(variable, attributeName);
    expressionAttributeValues.put(value, new AttributeValue().withS(attributeValue));
    if (StringUtils.equalsIgnoreCase(attributeName, offerConstants.ATTRIBUTE_CI)) {
      if (StringUtils.isNotBlank(filterExpression)) {
        filterExpression = filterExpression + and + greaterExpression;
      } else {
        filterExpression = greaterExpression;
      }
    } else if (StringUtils.equalsIgnoreCase(attributeName, offerConstants.ATTRIBUTE_CO)) {
      if (StringUtils.isNotBlank(filterExpression)) {
        filterExpression = filterExpression + and + lessThanExpression;
      } else {
        filterExpression = lessThanExpression;
      }
    }
    return filterExpression;
  }

  public String getFilterExpression(String attributeName,
                                    String attributeValue,
                                    Map<String, String> expressionAttributesNames,
                                    Map<String, AttributeValue> expressionAttributeValues,
                                    String filterExpression) {
    String variable = offerConstants.SEP + attributeName;
    String value = offerConstants.SEP_VAL + attributeName;
    String and = offerConstants.AND;
    String equal = offerConstants.EQUAL;
    String expresssion = variable + equal + value;
    expressionAttributesNames.put(variable, attributeName);
    if (StringUtils.equalsIgnoreCase(attributeName, offerConstants.IM)) {
      expressionAttributeValues.put(value, new AttributeValue().withN(attributeValue));
    } else {
      expressionAttributeValues.put(value, new AttributeValue().withS(attributeValue));
    }
    if (StringUtils.isNotBlank(filterExpression)) {
      filterExpression = filterExpression + and + expresssion;
    } else {
      filterExpression = expresssion;
    }
    return filterExpression;
  }

  public String getFilterExpressionForPotentialEnrollment(String attributeName,
                                                          String date1, String date2,
                                                          Map<String, String> expressionAttributesNames,
                                                          Map<String, AttributeValue> expressionAttributeValues,
                                                          String filterExpression) {
    String variable = offerConstants.SEP + attributeName;
    String and = offerConstants.AND;
    String expresssion = offerConstants.BETWEEN;
    expressionAttributesNames.put(variable, attributeName);
    expressionAttributeValues.put(offerConstants.V_0, new AttributeValue().withS(date1));
    expressionAttributeValues.put(offerConstants.V_0_P_2, new AttributeValue().withS(date2));
    if (StringUtils.equalsIgnoreCase(attributeName, offerConstants.ATTRIBUTE_CO)) {
      if (StringUtils.isNotBlank(filterExpression)) {
        filterExpression = filterExpression + and + expresssion;
      } else {
        filterExpression = expresssion;
      }
    }
    return filterExpression;
  }

  public String formatDate(String date) {
    SimpleDateFormat sm = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat smDate = new SimpleDateFormat("yyyyMMdd");
    try {
      Date da = (Date) smDate.parse(date);
      date = sm.format(da);
    } catch (Exception e) {
      LOGGER.error("Exception while parsing the date format {} ", ExceptionUtils.getStackTrace(e));
    }
    return date;
  }

  public List<offerHotelReservation> getHotelReservations(List<Map<String, AttributeValue>> itemList, String name) {
    List<offerHotelReservation> reservationRetrieveList = new ArrayList<>();
    for (Map<String, AttributeValue> map : itemList) {
      offerHotelReservation offerHotelReservation = new offerHotelReservation();
      for (Map.Entry<String, AttributeValue> entrySet : map.entrySet()) {
        String key = (String) entrySet.getKey();
        String value = entrySet.getValue().getS();
        if (StringUtils.isNotBlank(key)) {
          if (StringUtils.equalsIgnoreCase(key, offerConstants.CONFIRMATION)) {
            offerHotelReservation.setConfirmationNumber(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.CC)) {
            offerHotelReservation.setToken(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.MN)) {
            offerHotelReservation.setHotelMnemonic(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.CD)) {
            offerHotelReservation.setConfirmationDate(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.IM)) {
            value = entrySet.getValue().getN();
            offerHotelReservation.setImageId(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.ATTRIBUTE_CI)) {
            offerHotelReservation.setCheckInDate(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.GN)) {
            offerHotelReservation.setGivenName(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.ATTRIBUTE_CO)) {
            offerHotelReservation.setCheckOutDate(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.CX)) {
            offerHotelReservation.setCancellationNumber(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.SN)) {
            offerHotelReservation.setSurName(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.THIRD_PARTY)) {
            offerHotelReservation.setThirdPartyConfirmationNumber(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.EM)) {
            offerHotelReservation.setEmail(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.LY)) {
            offerHotelReservation.setLoyaltyId(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.IATA1)) {
            offerHotelReservation.setTravelAgentId(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.LINKID)) {
            offerHotelReservation.setLinkId(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.LINKTYPE)) {
            offerHotelReservation.setLinkType(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.RESSUBTYPE)) {
            offerHotelReservation.setReservationSubType(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.PHONE_NUMBER)) {
            offerHotelReservation.setPhone(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.LAST_4_CREDIT_CARD_DIGITS)) {
            offerHotelReservation.setLast4CreditCardDigits(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.TAP_AGENT_ID)) {
            offerHotelReservation.setTapAgentId(value);
          }
          if (StringUtils.equalsIgnoreCase(key, offerConstants.RATE_PLAN_CODE)) {
            offerHotelReservation.setRatePlanCode(value);
          }
          if (StringUtils.equalsIgnoreCase(name, offerConstants.RETRIEVE)) {

            if (StringUtils.equalsIgnoreCase(key, offerConstants.V)) {
              offerHotelReservation.setVersion(value);
            }

            if (offerHotelReservation != null) {
              String rawData = s3CommonUtil.getRawDataFromS3(offerHotelReservation);
              if (StringUtils.isNotBlank(rawData)) {
                offerHotelReservation.setRawData(rawData);
              }
            }
          }
        }
      }
      reservationRetrieveList.add(offerHotelReservation);
    }

    return reservationRetrieveList;
  }

  public List<offerHotelReservation> removeDupliReservations(List<offerHotelReservation> offerHotelReservationSet) {
    if (offerHotelReservationSet != null) {
      Map<String, offerHotelReservation> offerHotelReservationHashMap = new HashMap<>();
      Map<String, Integer> totalNoOfDuplicates = new HashMap<>();
      int count = 1;
      List<offerHotelReservation> offerHotelReservations = new ArrayList<>();
      for (offerHotelReservation offerHotelReservation : offerHotelReservationSet) {
        String confirmationNumber = offerHotelReservation.getConfirmationNumber();
        String confirmationDate = offerHotelReservation.getConfirmationDate();
        String key = confirmationNumber + confirmationDate;
        if (!offerHotelReservationHashMap.containsKey(key)) {
          offerHotelReservationHashMap.put(key, offerHotelReservation);
          offerHotelReservations.add(offerHotelReservation);
        } else {
          if (totalNoOfDuplicates.containsKey(offerHotelReservation.getConfirmationNumber())) {
            int value = totalNoOfDuplicates.get(offerHotelReservation.getConfirmationNumber());
            totalNoOfDuplicates.put(offerHotelReservation.getConfirmationNumber(), value + 1);
          } else {
            totalNoOfDuplicates.put(offerHotelReservation.getConfirmationNumber(), count);
          }
        }
      }
      LOGGER.info("Duplicate Entries {} ", totalNoOfDuplicates);
      return offerHotelReservations;
    }
    return null;
  }

  public String createFilterExpression(String searchKey,
                                       String searchValue,
                                       Map<String, String> expressionAttributesNames,
                                       Map<String, AttributeValue> expressionAttributeValues,
                                       String filterExpression) {

    //ci
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.CHECK_IN_DATE)) {
      filterExpression = getDateFilterExpression(offerConstants.ATTRIBUTE_CI,
          searchValue,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //co
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.CHECK_OUT_DATE)) {
      filterExpression = getDateFilterExpression(offerConstants.ATTRIBUTE_CO,
          searchValue,
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }

    //CC - last4Credit card digits
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.TOKEN_STRING)) {
      filterExpression = getFilterExpression(offerConstants.CC,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }

    //CC - token
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.LAST_4_CREDIT_CARD_DIGITS)) {
      filterExpression = filterCC(offerConstants.CC,
          searchValue.toLowerCase(),
          filterExpression,
          expressionAttributesNames,
          expressionAttributeValues
      );
    }

    //cf
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.CONFIRMATION_NUMBER)) {
      filterExpression = getFilterExpression(offerConstants.CONFIRMATION,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //cx
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.CANCELLATION_NUMBER)) {
      filterExpression = getFilterExpression(offerConstants.CX,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //gn
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.GIVEN_NAME)) {
      filterExpression = getFilterExpression(offerConstants.GN,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //sn
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.SURNAME)) {
      String surName = searchValue;
      if (StringUtils.isNotBlank(surName)) {
        if (StringUtils.contains(surName, '%')) {
          filterExpression = filterSurName(offerConstants.SN,
              surName.toLowerCase(),
              filterExpression,
              expressionAttributesNames,
              expressionAttributeValues);
        } else {
          filterExpression = getFilterExpression(offerConstants.SN,
              surName.toLowerCase(),
              expressionAttributesNames,
              expressionAttributeValues,
              filterExpression);
        }
      }
    }
    //ly
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.LOYALTY_ID)) {
      filterExpression = getFilterExpression(offerConstants.LY,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //em
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.SEARCH_KEY_EMAIL)) {
      filterExpression = getFilterExpression(offerConstants.EM,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //mn
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.HOTEL_MNEMONIC)) {
      filterExpression = getFilterExpression(offerConstants.MN,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //iata
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.TRAVEL_AGENT_ID)) {
      filterExpression = getFilterExpression(offerConstants.IATA1,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    //3p
    if (StringUtils.equalsIgnoreCase(searchKey, offerConstants.THIRD_PARTY_CONFIRMATION_NUMBER)) {
      filterExpression = getFilterExpression(offerConstants.THIRD_PARTY,
          searchValue.toLowerCase(),
          expressionAttributesNames,
          expressionAttributeValues,
          filterExpression);
    }
    return filterExpression;
  }

  public static String getPhoneNumberLast10Digits(String phoneNumber) {
    if (phoneNumber == null || phoneNumber.isEmpty()) {
      return null;
    }
    //Remove all non-numeric characters
    String numericPhone = phoneNumber.replaceAll("\\D", "");
    if (numericPhone.length() < 6) {
      return null;
    }
    if (numericPhone.length() > 10) {
      numericPhone = numericPhone.substring(numericPhone.length() - 10);
    }
    return numericPhone;
  }

  public static String getLast4CreditCardDigits(String cardNumber) {
    if (cardNumber == null || cardNumber.isEmpty()) {
      return null;
    }
    // Remove all non-numeric characters
    String numericCard = cardNumber.replaceAll("\\D", "");
    if (numericCard.length() < 4) {
      return null;
    }
    return numericCard.substring(numericCard.length() - 4);
  }
}