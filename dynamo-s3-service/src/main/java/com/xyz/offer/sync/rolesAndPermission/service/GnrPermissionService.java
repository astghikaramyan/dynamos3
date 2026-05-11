package com.xyz.offer.sync.rolesAndPermission.service;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.xyz.offer.sync.rolesAndPermission.common.AclTypeEnum;
import com.xyz.offer.sync.rolesAndPermission.common.ErrorCodeEnum;
import com.xyz.offer.sync.rolesAndPermission.common.Permission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;
import com.xyz.offer.sync.rolesAndPermission.common.UserPermission;
import com.xyz.offer.sync.rolesAndPermission.dao.offerDynamoRoleAndPermissionDAO;
import com.xyz.offer.sync.rolesAndPermission.dao.offerPermissionsDao;
import com.xyz.offer.sync.rolesAndPermission.dao.UserInfoOpenIdDAO;
import com.xyz.offer.sync.rolesAndPermission.exception.HRPException;
import com.xyz.offer.sync.rolesAndPermission.model.offerRolePermissionEntity;
import com.xyz.offer.sync.rolesAndPermission.model.OpenIDResponse;
import com.xyz.offer.sync.rolesAndPermission.model.request.offerRolePermissionRequest;
import com.xyz.offer.sync.rolesAndPermission.model.response.offerRolePermissionResponse;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.rolesAndPermission.util.UserRolesUtil;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Service
@Profile("!dev")
public class offerPermissionService {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerPermissionService.class);
  public static final String CALLING_offer_PERMISSIONS_DAO = "Calling offerPermissionsDao";
  public static final String ID_IS_EMPTY = "ID is empty";
  public static final String EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS = "Exception while fetching the permissions {} ";
  public static final String EXCEPTION_IN_FETCHING_FROM_DYNAMO_DB
      = " Exception in fetching the RolePermission entity in Dynamo DB";

  @Autowired
  private offerPermissionsDao offerPermissionsDao;
  @Autowired
  private offerDynamoRoleAndPermissionDAO offerDynamoRoleAndPermissionDAO;
  @Autowired
  private RolesAndPermissionProcessor rolesAndPermissionProcessor;
  @Autowired
  private UserInfoOpenIdDAO userInfoOpenIdDAO;
  @Autowired
  @Qualifier("rolePermissionsCache")
  private Cache<String, RolePermissions> rolePermissionsCache;

  @Autowired
  public offerPermissionService(offerPermissionsDao offerPermissionsDao,
                              offerDynamoRoleAndPermissionDAO offerDynamoRoleAndPermissionDAO,
                              RolesAndPermissionProcessor rolesAndPermissionProcessor) {
    this.offerPermissionsDao = offerPermissionsDao;
    this.offerDynamoRoleAndPermissionDAO = offerDynamoRoleAndPermissionDAO;
    this.rolesAndPermissionProcessor = rolesAndPermissionProcessor;
  }

  public RolePermissions getPermissions() {
    LOGGER.info("getPermissions from cache");
    RolePermissions rolePermissions = rolePermissionsCache.getIfPresent(offerConstants.ROLE_WEBoffer);
    if (rolePermissions == null) {
      LOGGER.info("getPermissions from the dynamoDB");
      try {
        LOGGER.info(CALLING_offer_PERMISSIONS_DAO);
        rolePermissions = offerPermissionsDao.fetchPermissions(offerConstants.ROLE_WEBoffer);
        rolePermissionsCache.put(offerConstants.ROLE_WEBoffer, rolePermissions);
      } catch (HRPException e) {
        LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
      }
    } else {
      LOGGER.info("rolePermissions is not null, returning from cache");
      return rolePermissions;
    }
    return rolePermissions;
  }

  public offerRolePermissionResponse addPermissions(offerRolePermissionRequest request) {

    LOGGER.info("Adding permissions for role: {}", request.getRole());
    RolePermission rolePermission = processRolesAndPermission(request);
    offerRolePermissionEntity entity = new offerRolePermissionEntity();
    entity.setRolePermission(makeJson(rolePermission));
    offerRolePermissionEntity offerRolePermissionEntity = rolesAndPermissionProcessor
        .saveRolesAndPermissionToDB(entity, request.getRole());
    offerRolePermissionResponse response = new offerRolePermissionResponse();
    RolePermission rolePermissionRespObj = processEntity(offerRolePermissionEntity);
    response.setPermission(rolePermissionRespObj.getPermission());
    response.setRole(rolePermissionRespObj.getRole());
    return response;
  }

  public RolePermission processEntity(offerRolePermissionEntity offerRolePermissionEntity) {
    ObjectMapper objectMapper = new ObjectMapper();
    RolePermission rolePermission = null;
    try {
      rolePermission = objectMapper.readValue(offerRolePermissionEntity.getRolePermission(), RolePermission.class);
    } catch (JsonProcessingException e) {
      LOGGER.error("Error while processing the RolePermission for response mapping from Dynamo DB {}",
          ExceptionUtils.getStackTrace(e));
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, " Exception in saving the RolePermission entity in Dynamo DB");
    }
    return rolePermission;
  }

  public static String makeJson(RolePermission rolePermission) {
    String result = null;
    try {
      result = new ObjectMapper()
          .writerFor(RolePermission.class)
          .writeValueAsString(rolePermission);
    } catch (JsonProcessingException e) {
      LOGGER.error("Error parsing the RolePermission entity saving to DynamoDB {}", ExceptionUtils.getStackTrace(e));
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, "Error parsing the RolePermission entity saving to DynamoDB");
    }
    return result;
  }

  public RolePermission processRolesAndPermission(offerRolePermissionRequest request) {
    LOGGER.info("Inside processRolesAndPermission: {}", request.getRole());
    String role = request.getRole();
    Permission reqPermissionObject = request.getPermission();
    RolePermission rolePermissionEntity = new RolePermission();
    Permission entityPermissionObj = new Permission();
    entityPermissionObj.setAdmin(reqPermissionObject.isIsAdmin());
    entityPermissionObj.setCanSendGRU(reqPermissionObject.isCanSendGRU());
    entityPermissionObj.setCanSendFolio(reqPermissionObject.isCanSendFolio());
    entityPermissionObj.setCanViewPII(reqPermissionObject.isCanViewPII());
    entityPermissionObj.setCanAccess(reqPermissionObject.isCanAccess());
    rolePermissionEntity.setPermission(entityPermissionObj);
    rolePermissionEntity.setRole(role);
    LOGGER.info("Inside processRolesAndPermission, Permission to save : {}", entityPermissionObj);
    LOGGER.info("Inside processRolesAndPermission, rolePermissionEntity to save : {}", rolePermissionEntity);
    return rolePermissionEntity;
  }

  public offerRolePermissionResponse updatePermissions(offerRolePermissionRequest request, String id) throws HRPException {
    if (id != null && !id.isEmpty()) {

      LOGGER.info("Fetching to find the permissions with ID {}", id);
      RolePermissions rolePermissions = new RolePermissions();
      try {
        LOGGER.info(CALLING_offer_PERMISSIONS_DAO);
        rolePermissions = offerPermissionsDao.fetchPermissionForId(offerConstants.ROLE_WEBoffer, offerConstants.ROLE.concat(id));
      } catch (Exception e) {
        LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
        throw new HRPException(
            ErrorCodeEnum.UNKNOWN_ERROR, EXCEPTION_IN_FETCHING_FROM_DYNAMO_DB);
      }
      if (rolePermissions != null && !rolePermissions.isEmpty()
          && rolePermissions.get(0) != null
          && rolePermissions.get(0).getRole() != null
          && rolePermissions.get(0).getRole().equals(id)
          && request != null
          && request.getRole() != null && request.getRole().equals(id)) {

        LOGGER.info("Calling addPermissions to update the permission values with request {}", request);
        offerRolePermissionResponse response = addPermissions(request);

        LOGGER.info("Permissions got added and response is {}", response);
        return response;
      } else {
        LOGGER.error("Entity not found with ID {}", id);
        return null;
      }
    } else {
      LOGGER.error(ID_IS_EMPTY);
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, ID_IS_EMPTY);
    }
  }

  public String deletePermissions(String id) throws HRPException {
    if (id != null && !id.isEmpty()) {

      LOGGER.info("Fetching to find the permissions with ID {}", id);
      RolePermissions rolePermissions = new RolePermissions();
      try {
        LOGGER.info(CALLING_offer_PERMISSIONS_DAO);
        rolePermissions = offerPermissionsDao.fetchPermissionForId(offerConstants.ROLE_WEBoffer, offerConstants.ROLE.concat(id));
      } catch (Exception e) {
        LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
        throw new HRPException(
            ErrorCodeEnum.UNKNOWN_ERROR, EXCEPTION_IN_FETCHING_FROM_DYNAMO_DB);
      }
      if (rolePermissions != null && !rolePermissions.isEmpty()
          && rolePermissions.get(0) != null
          && rolePermissions.get(0).getRole() != null
          && rolePermissions.get(0).getRole().equals(id)) {

        try {
          LOGGER.info("Deleting permissions with ID {}", id);
          rolesAndPermissionProcessor.deletePermission(id);
          LOGGER.info("Deleted permissions with ID {}", id);
          return "Success";
        } catch (Exception e) {
          LOGGER.error("Exception while deleting the permissions {} ", ExceptionUtils.getStackTrace(e));
          throw new HRPException(
              ErrorCodeEnum.UNKNOWN_ERROR, " Exception in deleting the RolePermission entity in Dynamo DB");
        }
      } else {
        LOGGER.error("Entity not found with ID {}", id);
        return "Entity not found with ID " + id;
      }
    } else {
      LOGGER.error(ID_IS_EMPTY);
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, ID_IS_EMPTY);
    }
  }

  public offerRolePermissionResponse getPermissionsForRole(String role) {
    LOGGER.info("Fetching to find the permissions with role {}", role);
    RolePermissions rolePermissions = new RolePermissions();
    try {
      LOGGER.info(CALLING_offer_PERMISSIONS_DAO);
      rolePermissions = offerPermissionsDao.fetchPermissionForId(offerConstants.ROLE_WEBoffer, offerConstants.ROLE.concat(role));
    } catch (Exception e) {
      LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, EXCEPTION_IN_FETCHING_FROM_DYNAMO_DB);
    }
    if (rolePermissions != null && !rolePermissions.isEmpty()
        && rolePermissions.get(0) != null
        && rolePermissions.get(0).getRole() != null
        && rolePermissions.get(0).getRole().equals(role)) {
      offerRolePermissionResponse response = new offerRolePermissionResponse();
      response.setRole(rolePermissions.get(0).getRole());
      response.setPermission(rolePermissions.get(0).getPermission());
      return response;
    } else {
      LOGGER.error("Entity not found with role {}", role);
      return null;
    }
  }

  public OpenIDResponse invokeUserInfoOpenID(String xyzPingToken) throws ValidationException {
    LOGGER.debug("InvokeUserInfoOpenID with xyzPingToken {}", xyzPingToken);
    OpenIDResponse openIDResponse = null;
    try {
      openIDResponse = userInfoOpenIdDAO.retrieveUserRoles(xyzPingToken);
    } catch (Exception e) {
      LOGGER.error("Exception while invoking userInfoOpenID {} ", ExceptionUtils.getStackTrace(e));
    }
    return openIDResponse;
  }

  public UserPermissionsResult getUserPermissions(String xyzPingToken) {
    LOGGER.info("getUserPermissions with xyzPingToken");
    UserPermissionsResult userPermissionsResult = new UserPermissionsResult();
    Permission combinedPermission = new Permission();
    try {
      //Invoke OpenID to get the roles
      OpenIDResponse openIDResponse = invokeUserInfoOpenID(xyzPingToken);

      //fetch the roles from dynamoDB and combine the permissions
      fetchRoleAndCombinePermissions(openIDResponse, userPermissionsResult, combinedPermission);
      //set permissions for the logged in user back in response
      UserPermission userPermission = new UserPermission();
      userPermission.setPermission(combinedPermission);

      appendACLs(openIDResponse, userPermission);

      //return the combined permissions from the response
      userPermissionsResult.setUserPermission(userPermission);
    } catch (Exception e) {
      LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
      throw new HRPException(
          ErrorCodeEnum.UNKNOWN_ERROR, " Exception in fetching the RolePermission entity from Dynamo DB");
    }

    return userPermissionsResult;
  }

  public void appendACLs(OpenIDResponse openIDResponse, UserPermission userPermission) {
    if (openIDResponse != null) {
      List<String> roles = openIDResponse.getRoles();
      List<String> acls = UserRolesUtil.extractACLs(roles);
      //Set the ACLs for the user
      if (acls != null && !acls.isEmpty()) {
        if (acls.contains("ALL") || acls.stream().anyMatch(s -> s.contains("*"))) {
          userPermission.setAclType(AclTypeEnum.ALL);
        } else {
          List<String> list = new ArrayList<>();
          acls.forEach(s -> list.addAll(Arrays.asList(s.split(",", -1))));
          userPermission.setAcls(list.stream().distinct().collect(Collectors.toList()));
          userPermission.setAclType(AclTypeEnum.USE_LIST);
        }
      }
    }
  }

  public Permission fetchRoleAndCombinePermissions(OpenIDResponse openIDResponse,
                                                   UserPermissionsResult userPermissionsResult,
                                                   Permission combinedPermission) {
    LOGGER.info("Inside fetchRoleAndCombinePermissions");
    LOGGER.info("OpenIDResponse {}", openIDResponse);
    if (openIDResponse == null) {
      LOGGER.info("openIDResponse is null, sending default permissions");
      return new Permission();
    }
    List<String> roles = UserRolesUtil.extractRoles(openIDResponse);
    LOGGER.info("Roles {}", roles);
    //fetch all the roles from dynamoDBDB
    RolePermissions rolePermissions = getPermissions();
    //Uncomment below when testing in local
    // Combine permissions for all the roles
    for (String role : roles) {
      Permission permission = UserRolesUtil.getPermissionForRole(role, rolePermissions);
      if (permission != null) {
        combinePermissions(combinedPermission, permission);
      }
    }
    userPermissionsResult.setUserId(openIDResponse.getSub());
    return combinedPermission;
  }

  public void combinePermissions(Permission combined, Permission toAdd) {
    combined.setAdmin(combined.isIsAdmin() || toAdd.isIsAdmin());
    combined.setCanSendGRU(combined.isCanSendGRU() || toAdd.isCanSendGRU());
    combined.setCanSendFolio(combined.isCanSendFolio() || toAdd.isCanSendFolio());
    combined.setCanViewPII(combined.isCanViewPII() || toAdd.isCanViewPII());
    combined.setCanAccess(combined.isCanAccess() || toAdd.isCanAccess());
  }

  public void getRolePermissionsLocally() {
    try {
      Resource resource = new ClassPathResource("data/rolePermission.json");
      String rolepermStr = new String(Files.readAllBytes(resource.getFile().toPath()));
      ObjectMapper mapper = new ObjectMapper();
      RolePermissions rolePermissions = mapper.readValue(rolepermStr, RolePermissions.class);
      LOGGER.info("RolePermissions2 extracted from file: {}", rolePermissions);
    } catch (Exception e) {
      LOGGER.error(EXCEPTION_WHILE_FETCHING_THE_PERMISSIONS, ExceptionUtils.getStackTrace(e));
    }
  }
}