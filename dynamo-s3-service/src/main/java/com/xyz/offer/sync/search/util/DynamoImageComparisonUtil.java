package com.xyz.offer.sync.search.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.xyz.offer.sync.search.constant.offerConstants;

@Component
@Profile("!dev")
public class DynamoImageComparisonUtil {

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  public List<Map<String, AttributeValue>> retrieveReservations(String pk, String confirmationNumber,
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
    List<Map<String, AttributeValue>> itemList = dynamoCommonUtil.createQueryRequest(pk,
        filterExpression,
        expressionAttributesNames,
        expressionAttributeValues, null, null).getMapList();
    return itemList;
  }
}
