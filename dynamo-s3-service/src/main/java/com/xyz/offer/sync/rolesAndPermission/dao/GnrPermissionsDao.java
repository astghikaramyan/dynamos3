package com.xyz.offer.sync.rolesAndPermission.dao;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;
import com.xyz.offer.sync.rolesAndPermission.exception.HRPException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.util.DynamoCommonUtil;

@Component
@Profile("!dev")
public class offerPermissionsDao {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerPermissionsDao.class);

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  public RolePermissions fetchPermissions(String pk) throws HRPException {

    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();

    LOGGER.info("Fetching permissions for role - PK: {}", pk);

    return dynamoCommonUtil.createQueryRequestForPermissions(pk, expressionAttributesNames, expressionAttributeValues);
  }

  public RolePermissions fetchPermissionForId(String pk, String sk) throws HRPException {

    Map<String, String> expressionAttributesNames = new HashMap<>();
    Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();

    LOGGER.info("Fetching permissions for role - SK {}", sk);

    return dynamoCommonUtil.createQueryRequestForPermissionsForId(pk, sk, expressionAttributesNames,
        expressionAttributeValues);
  }
}