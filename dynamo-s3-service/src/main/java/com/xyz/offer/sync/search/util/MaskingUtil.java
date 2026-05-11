package com.xyz.offer.sync.search.util;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.xyz.offer.sync.rolesAndPermission.common.Permission;
import com.xyz.offer.sync.rolesAndPermission.common.UserPermission;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;

@Component
public class MaskingUtil {

  private static final Logger LOGGER = LoggerFactory.getLogger(MaskingUtil.class);

  @Value("#{'${keys.to.mask}'.split(',')}")
  private Set<String> keysToMask;

  @Value("#{'${keys.to.exclude}'.split(',')}")
  private Set<String> keysToExclude;

  public void maskPIIDataBasedOnUserPermission(Permission permission,
                                               List<offerHotelReservation> offerHotelReservationRetrieveList) {
    if (permission == null) {
      LOGGER.info("Permission is null");
      return;
    }
    if (offerHotelReservationRetrieveList == null) {
      LOGGER.info("offerHotelReservationList is null");
      return;
    }
    LOGGER.info("permission.isCanViewPII: {}", permission.isCanViewPII());
    for (offerHotelReservation offerHotelReservation : offerHotelReservationRetrieveList) {
      if (offerHotelReservation.getGivenName() != null) {
        offerHotelReservation.setGivenName(maskValue(offerHotelReservation.getGivenName()));
      }
      if (offerHotelReservation.getSurName() != null) {
        offerHotelReservation.setSurName(maskValue(offerHotelReservation.getSurName()));
      }
      if (offerHotelReservation.getLoyaltyId() != null) {
        offerHotelReservation.setEmail(maskValue(offerHotelReservation.getLoyaltyId()));
      }
      if (offerHotelReservation.getEmail() != null) {
        offerHotelReservation.setEmail(maskValue(offerHotelReservation.getEmail()));
      }
      String rawData = offerHotelReservation.getRawData();
      LOGGER.debug("rawData: {}", rawData);
      if (StringUtils.isNotBlank(rawData)) {
        String maskedData = getMaskedData(rawData);
        LOGGER.debug("maskedData: {}", maskedData);
        if (StringUtils.isNotBlank(maskedData)) {
          offerHotelReservation.setRawData(maskedData);
        }
      }
    }
  }

  private String getMaskedData(String rawData) {
    if (rawData == null) {
      return StringUtils.EMPTY;
    }
    try {
      LOGGER.info("keysToMask: {}", keysToMask);
      return maskJsonValues(rawData);
    } catch (Exception ex) {
      LOGGER.error("Error in converting raw data to masked data.", ex);
      return StringUtils.EMPTY;
    }
  }

  private String maskJsonValues(String jsonString) throws IOException {
    ObjectMapper objMapper = new ObjectMapper();
    JsonNode jsonNode = objMapper.readTree(jsonString);
    if (jsonNode == null) {
      return StringUtils.EMPTY;
    }
    ObjectNode maskedNode = (ObjectNode) jsonNode;
    maskNode(jsonNode);
    return objMapper.writeValueAsString(maskedNode);
  }

  private void maskNode(JsonNode node) {
    if (node == null) {
      return;
    }
    if (node.isObject()) {
      ObjectNode objectNode = (ObjectNode) node;
      objectNode.fieldNames().forEachRemaining(field -> {
        JsonNode fieldValue = objectNode.get(field);
        if (keysToMask.contains(field)) {
          maskAllSubfields(fieldValue);
        } else {
          maskNode(fieldValue);
        }
      });
    } else if (node.isArray()) {
      ArrayNode arrayNode = (ArrayNode) node;
      for (int i = 0; i < arrayNode.size(); i++) {
        maskNode(arrayNode.get(i));
      }
    }
  }

  private void maskAllSubfields(JsonNode node) {
    if (node == null) {
      return;
    }
    if (node.isObject()) {
      ObjectNode objectNode = (ObjectNode) node;
      objectNode.fieldNames().forEachRemaining(field -> {
        JsonNode fieldValue = objectNode.get(field);
        if (fieldValue.isTextual() || fieldValue.isNumber() || isArrayContainingAllStrings(fieldValue)) {
          if (keysToExclude.contains(field)) {
            objectNode.put(field, fieldValue.asText());
          } else {
            if (fieldValue.isArray() && isArrayContainingAllStrings(fieldValue)) {
              ArrayNode arrayNode = (ArrayNode) fieldValue;
              for (int i = 0; i < arrayNode.size(); i++) {
                arrayNode.set(i, new TextNode(maskValue(arrayNode.get(i).asText())));
              }
            } else {
              objectNode.put(field, maskValue(fieldValue.asText()));
            }
          }
        } else {
          maskAllSubfields(fieldValue);
        }
      });
    } else if (node.isArray()) {
      ArrayNode arrayNode = (ArrayNode) node;
      for (int i = 0; i < arrayNode.size(); i++) {
        maskAllSubfields(arrayNode.get(i));
      }
    }
  }

  private boolean isArrayContainingAllStrings(JsonNode fieldValue) {
    if (fieldValue == null || !fieldValue.isArray()) {
      return false;
    }
    for (JsonNode element : fieldValue) {
      if (!element.isTextual()) {
        return false;
      }
    }
    return true;
  }

  private String maskValue(String value) {
    if (value == null) {
      return StringUtils.EMPTY;
    }
    return value.replaceAll(".", "*");
  }

  public void maskFieldsForSearchScreen(List<offerHotelReservation> results,
                                        UserPermissionsResult userPermissionsResult) {
    String maskedLoyaltyID = null;
    String maskedSurName = null;
    String maskedGivenName = null;
    if (userPermissionsResult != null) {
      UserPermission userPermission = userPermissionsResult.getUserPermission();
      if (userPermission != null) {
        Permission permission = userPermission.getPermission();

        if (permission != null && Boolean.FALSE.equals(permission.isCanViewPII())) {
          for (offerHotelReservation result : results) {
            if (result.getLoyaltyId() != null) {
              maskedLoyaltyID = maskValue(result.getLoyaltyId());
              result.setLoyaltyId(maskedLoyaltyID);
            }
            if (result.getSurName() != null) {
              maskedSurName = maskValue(result.getSurName());
              result.setSurName(maskedSurName);
            }
            if (result.getGivenName() != null) {
              maskedGivenName = maskValue(result.getGivenName());
              result.setGivenName(maskedGivenName);
            }
          }
        }
      }
    }
  }
}