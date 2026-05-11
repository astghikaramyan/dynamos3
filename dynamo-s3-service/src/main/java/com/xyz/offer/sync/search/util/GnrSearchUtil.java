package com.xyz.offer.sync.search.util;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;
import com.xyz.offer.sync.search.searchUtil.ExecutionPlan;
import com.xyz.offer.sync.search.searchUtil.SearchTableMetadata;

@Component
@Profile("!dev")
public class offerSearchUtil {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerSearchUtil.class);

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  public String getSk(String table, offerReservationRequest rq, Map<String, String> skFieldMap) {
    String sk = null;
    String checkInDate = rq.getCheckInDate();
    if (StringUtils.isNotBlank(table)) {
      switch (table) {
        case offerConstants.PK_CF: {
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.CF_SK + checkInDate;
          }
          break;
        }
        case offerConstants.PK_EMAIL: {
          //ci cf cd
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.EMAIL_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_LOY: {
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.LOY_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_LOY2: {
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.LOY2_SK + checkInDate;
            if (StringUtils.isNotBlank(rq.getCheckOutDate())) {
              sk = sk + "#" + rq.getCheckOutDate();
            }
          }
          break;
        }
        case offerConstants.PK_TOK: {
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.TOKEN_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_CX: {
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.CANCEL_SK + checkInDate;
          }
          break;
        }
        case offerConstants.PK_3P: {
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.THIRDPARTY_CF_NBR_SK + checkInDate;
          }
          break;
        }
        case offerConstants.PK_HOTEL: {
          //ci,sn,gn,cf,cd
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.HOTEL_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(surName)) {
            sk = sk + "#" + surName;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(givenName)) {
            sk = sk + "#" + givenName;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          break;
        }
        case offerConstants.PK_IATA: {
          //ci,sn,gn,cf,cd
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.IATA_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(surName)) {
            sk = sk + "#" + surName;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(givenName)) {
            sk = sk + "#" + givenName;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          break;
        }
        case offerConstants.PK_CI: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.CI_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(checkOutDate)) {
            sk = sk + "#" + checkOutDate;
          }
          break;
        }
        case offerConstants.PK_CO: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.CO_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(checkOutDate)) {
            sk = sk + "#" + checkOutDate;
          }
          break;
        }
        case offerConstants.PK_IATA2: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.IATA2_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(checkOutDate)) {
            sk = sk + "#" + checkOutDate;
          }
          break;
        }
        case offerConstants.PK_IATA3: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.IATA3_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(checkOutDate)) {
            sk = sk + "#" + checkOutDate;
          }
          break;
        }
        case offerConstants.PK_IATA4: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.IATA4_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(checkOutDate)) {
            sk = sk + "#" + checkOutDate;
          }
          break;
        }
        case offerConstants.PK_LINK: {
          //ci, cf, cd
          String confirmationNumber = rq.getConfirmationNumber();
          String checkOutDate = rq.getCheckOutDate();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.LINK_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          break;
        }
        case offerConstants.PK_PHONE: {
          //ci, cf
          String confirmationNumber = rq.getConfirmationNumber();
          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.PN_SK + checkInDate;
          }
          if (StringUtils.isNotBlank(sk) && StringUtils.isNotBlank(confirmationNumber)) {
            sk = sk + "#" + confirmationNumber;
          }
          break;
        }
        case offerConstants.PK_NAME1: {
          // SK: ci#cf#cd
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.NAME1_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_NAME2: {
          // SK: ci#co#cf#cd
          String checkOutDate = rq.getCheckOutDate();
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.NAME2_SK + checkInDate;
            if (StringUtils.isNotBlank(checkOutDate)) {
              sk = sk + "#" + checkOutDate;
            }
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_NAME3: {
          // SK: ci#cf#cd
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.NAME3_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        case offerConstants.PK_NAME4: {
          // SK: ci#cf#cd
          String confirmationNumber = rq.getConfirmationNumber();

          if (StringUtils.isNotBlank(checkInDate)) {
            sk = offerConstants.NAME4_SK + checkInDate;
            if (StringUtils.isNotBlank(confirmationNumber)) {
              sk = sk + "#" + confirmationNumber;
            }
          }
          break;
        }
        default: {
          break;
        }
      }
    }
    return sk;
  }

  public String getPk(String table, offerReservationRequest rq) {

    String pk = null;
    if (StringUtils.isNotBlank(table)) {
      switch (table) {
        case offerConstants.PK_CF: {
          String confirmationNumber = rq.getConfirmationNumber();
          if (StringUtils.isNotBlank(confirmationNumber)) {
            pk = offerConstants.CF + confirmationNumber;
          }
          break;
        }
        case offerConstants.PK_EMAIL: {
          String email = rq.getEmail();
          if (StringUtils.isNotBlank(email)) {
            pk = offerConstants.EMAIL + email;
          }
          break;
        }
        case offerConstants.PK_LOY: {
          String loyaltyId = rq.getLoyaltyId();
          if (StringUtils.isNotBlank(loyaltyId)) {
            pk = offerConstants.LOY + loyaltyId;
          }
          break;
        }
        case offerConstants.PK_TOK: {
          String token = rq.getToken();
          if (StringUtils.isNotBlank(token)) {
            pk = offerConstants.TOKEN + token;
          }
          break;
        }
        case offerConstants.PK_CX: {
          String cancellationNumber = rq.getCancellationNumber();
          if (StringUtils.isNotBlank(cancellationNumber)) {
            pk = offerConstants.CANCEL + cancellationNumber;
          }
          break;
        }
        case offerConstants.PK_3P: {
          String thirdPartyConfirmationNumber = rq.getThirdPartyConfirmationNumber();
          if (StringUtils.isNotBlank(thirdPartyConfirmationNumber)) {
            pk = offerConstants.THIRDPARTY_CF_NBR + thirdPartyConfirmationNumber.toLowerCase();
          }
          break;
        }
        case offerConstants.PK_HOTEL: {
          String hotelMnemonic = rq.getHotelMnemonic();
          if (StringUtils.isNotBlank(hotelMnemonic)) {
            pk = offerConstants.HOTEL + hotelMnemonic;
          }
          break;
        }
        case offerConstants.PK_IATA: {
          String travelAgentId = rq.getTravelAgentId();
          String hotelMnemonic = rq.getHotelMnemonic();
          if (StringUtils.isNotBlank(travelAgentId) && StringUtils.isNotBlank(hotelMnemonic)) {
            pk = offerConstants.IATA + travelAgentId + "#" + hotelMnemonic;
          }
          break;
        }
        case offerConstants.PK_CI: {
          //ci, l4
          String checkInDate = rq.getCheckInDate();
          String last4digits = rq.getLast4CreditCardDigits();
          if (StringUtils.isNotBlank(checkInDate) && StringUtils.isNotBlank(last4digits)) {
            pk = offerConstants.CI + checkInDate + "#" + last4digits;
          }
          break;
        }
        case offerConstants.PK_CO: {
          //co, l4
          String checkOutDate = rq.getCheckOutDate();
          String last4digits = rq.getLast4CreditCardDigits();
          if (StringUtils.isNotBlank(checkOutDate) && StringUtils.isNotBlank(last4digits)) {
            pk = offerConstants.CO + checkOutDate + "#" + last4digits;
          }
          break;
        }
        case offerConstants.PK_IATA2: {
          //iata, l4
          String travelAgentId = rq.getTravelAgentId();
          String last4digits = rq.getLast4CreditCardDigits();
          if (StringUtils.isNotBlank(travelAgentId) && StringUtils.isNotBlank(last4digits)) {
            pk = offerConstants.IATA2 + travelAgentId + "#" + last4digits;
          }
          break;
        }
        case offerConstants.PK_IATA3: {
          //iata, sn, gn
          String travelAgentId = rq.getTravelAgentId();
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          if (StringUtils.isNotBlank(travelAgentId)
              && StringUtils.isNotBlank(surName)
              && StringUtils.isNotBlank(givenName)) {
            pk = offerConstants.IATA3 + travelAgentId + "#" + surName + "#" + givenName;
          }
          break;
        }
        case offerConstants.PK_IATA4: {
          //iata, sn
          String travelAgentId = rq.getTravelAgentId();
          String surName = rq.getSurName();
          if (StringUtils.isNotBlank(travelAgentId) && StringUtils.isNotBlank(surName)) {
            pk = offerConstants.IATA4 + travelAgentId + "#" + surName;
          }
          break;
        }
        case offerConstants.PK_LINK: {
          //linkId
          String linkId = rq.getLinkId();
          if (StringUtils.isNotBlank(linkId)) {
            pk = offerConstants.LINK + linkId;
          }
          break;
        }
        case offerConstants.PK_PHONE: {
          String phoneNumber = rq.getPhone();
          if (StringUtils.isNotBlank(phoneNumber)) {
            var phoneNumberLast10Digits = DynamoCommonUtil.getPhoneNumberLast10Digits(phoneNumber);
            if (phoneNumberLast10Digits == null) {
              LOGGER.warn("Phone number {} is not valid", phoneNumber);
              return null;
            }
            pk = offerConstants.PHONE + phoneNumberLast10Digits;
          }
          break;
        }
        // NEW CASES FOR F55315 - lastName+firstName+X-1 user story
        case offerConstants.PK_NAME1: {
          // lastName+firstName+CO: NAME1#sn#gn#co
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String checkOutDate = rq.getCheckOutDate();

          if (StringUtils.isNotBlank(surName) && StringUtils.isNotBlank(givenName) && StringUtils.isNotBlank(checkOutDate)) {
            pk = offerConstants.NAME1 + surName.toUpperCase() + "#"
                    + givenName.toUpperCase() + "#" + checkOutDate.toUpperCase();
          }
          break;
        }
        case offerConstants.PK_NAME2: {
          // lastName+firstName+CI: NAME2#sn#gn#ci
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String checkInDate = rq.getCheckInDate();

          if (StringUtils.isNotBlank(surName) && StringUtils.isNotBlank(givenName) && StringUtils.isNotBlank(checkInDate)) {
            pk = offerConstants.NAME2 + surName.toUpperCase() + "#"
                    + givenName.toUpperCase() + "#" + checkInDate.toUpperCase();
          }
          break;
        }
        case offerConstants.PK_NAME3: {
          // lastName+firstName+HOTEL: NAME3#sn#gn#hotel
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String hotelMnemonic = rq.getHotelMnemonic();

          if (StringUtils.isNotBlank(surName) && StringUtils.isNotBlank(givenName)
                  && StringUtils.isNotBlank(hotelMnemonic)) {
            pk = offerConstants.NAME3 + surName.toUpperCase() + "#"
                    + givenName.toUpperCase() + "#" + hotelMnemonic.toUpperCase();
          }
          break;
        }
        case offerConstants.PK_NAME4: {
          // lastName+firstName+last4creditcard: NAME4#sn#gn#l4
          String surName = rq.getSurName();
          String givenName = rq.getGivenName();
          String last4CreditCardDigits = DynamoCommonUtil.getLast4CreditCardDigits(rq.getLast4CreditCardDigits());

          if (StringUtils.isNotBlank(surName) && StringUtils.isNotBlank(givenName)
                  && StringUtils.isNotBlank(last4CreditCardDigits)) {
            pk = offerConstants.NAME4 + surName.toUpperCase() + "#"
                    + givenName.toUpperCase() + "#" + last4CreditCardDigits.toUpperCase();
          }
          break;
        }
        case offerConstants.PK_LOY2: {
          var tapAgentId = rq.getTapAgentId();
          if (StringUtils.isNotBlank(tapAgentId)) {
            pk = offerConstants.LOY2 + tapAgentId;
          }
          break;
        }
        default: {
          break;
        }
      }
    }
    return pk;
  }

  public offerSearchDto getSearchTableMetaData(ExecutionPlan executionPlan, offerReservationRequest offerReservationRequest) {
    offerSearchDto offerSearchDto = new offerSearchDto();
    Map<String, String> pkFieldMap = null;
    Map<String, String> skFieldMap = null;
    if (executionPlan != null && executionPlan.getSearchTable() != null) {
      SearchTableMetadata searchTable = executionPlan.getSearchTable();
      LOGGER.debug("SearchTableMetadata {}", searchTable);
      if (searchTable.getTable() != null) {
        if (searchTable.getPkFields() != null) {
          List<String> pkFieldsList = searchTable.getPkFields();
          pkFieldMap = pkFieldMap(pkFieldsList, offerReservationRequest);
          offerSearchDto.setPkFieldMap(pkFieldMap);
        }
        if (searchTable.getSkFields() != null) {
          List<String> skFieldsList = searchTable.getSkFields();
          skFieldMap = skFieldMap(skFieldsList, offerReservationRequest);
          LOGGER.debug("skFieldsList {} skFildMap {}", skFieldsList, skFieldMap);
          offerSearchDto.setSkFieldMap(skFieldMap);
        }
        Map<String, String> predicateFieldMap = predicateFieldMap(offerReservationRequest, pkFieldMap, skFieldMap);
        offerSearchDto.setTable(searchTable.getTable());
        offerSearchDto.setPredicateFieldMap(predicateFieldMap);
      }
    }
    return offerSearchDto;
  }

  private Map<String, String> pkFieldMap(List<String> pkFields, offerReservationRequest offerReservationRequest) {
    Map<String, String> pkFieldMap = new HashMap<>();
    Map<String, String> objectMap = getObjectMap(offerReservationRequest);
    for (String pkField : pkFields) {
      String value = objectMap.get(pkField.toLowerCase());
      if (StringUtils.isNotBlank(value)) {
        pkFieldMap.put(pkField.toLowerCase(), value);
      }
    }
    return pkFieldMap;
  }

  private Map<String, String> skFieldMap(List<String> skFields, offerReservationRequest offerReservationRequest) {
    Map<String, String> skFieldMap = new HashMap<>();
    if (StringUtils.isBlank(offerReservationRequest.getCheckOutDate())) {
      Map<String, String> objectMap = getObjectMap(offerReservationRequest);
      for (String skField : skFields) {
        String value = objectMap.get(skField.toLowerCase());
        if (StringUtils.isNotBlank(value)) {
          skFieldMap.put(skField.toLowerCase(), value);
        } else {
          return skFieldMap;
        }
      }
    }
    return skFieldMap;
  }

  private Map<String, String> predicateFieldMap(offerReservationRequest offerReservationRequest,
                                                Map<String, String> pkFieldMap,
                                                Map<String, String> skFieldMap) {
    Map<String, String> predicateFieldMap = new HashMap<>();
    Map<String, String> objectMap = getObjectMap(offerReservationRequest);
    Set<String> keys = objectMap.keySet();
    for (String key : keys) {
      if (!pkFieldMap.containsKey(key.toLowerCase()) && !skFieldMap.containsKey(key.toLowerCase())) {
        String value = objectMap.get(key);
        predicateFieldMap.put(key.toLowerCase(), value);
      }
    }
    return predicateFieldMap;
  }

  private Map<String, String> getObjectMap(Object obj) {
    Map<String, String> map = new HashMap<>();
    try {
      Method[] methods = obj.getClass().getMethods();
      for (Method m : methods) {
        if (m.getName().startsWith(offerConstants.GET) && !m.getName().startsWith(offerConstants.GET_CLASS)) {
          String value = (String) m.invoke(obj);
          if (StringUtils.isNotBlank(value)) {
            map.put(m.getName().substring(3).toLowerCase(), String.valueOf(value));
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while preparing the getObjectMap {} ", ExceptionUtils.getStackTrace(e));
    }
    return map;
  }

  public String getMonth(LocalDate date) {
    String monthCheckin = String.valueOf(Optional.ofNullable(date)
        .map(LocalDate::getMonthValue)
        .orElse(0));
    if (monthCheckin.length() == 1) {
      monthCheckin = offerConstants.ZERO + monthCheckin;
    }
    return monthCheckin;
  }

  public String getMonthForQuarter(LocalDate date) {
    int monthForQuarter = Optional.ofNullable(date)
        .map(LocalDate::getMonthValue)
        .orElse(0);
    int quarterToday = ((monthForQuarter - 1) / 3) + 1;
    switch (quarterToday) {
      case (1): {
        return "01";
      }
      case (2): {
        return "04";
      }
      case (3): {
        return "07";
      }
      case (4): {
        return "10";
      }
      default: {
        break;
      }
    }
    return null;
  }

  public String getYear(LocalDate date) {
    return String.valueOf(Optional.ofNullable(date)
        .map(LocalDate::getYear)
        .orElse(0));
  }
}