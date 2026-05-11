package com.xyz.offer.sync.search.util;

import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.common.log.Application;
import com.xyz.enterprise.common.log.Error;
import com.xyz.enterprise.common.log.Permission;
import com.xyz.enterprise.common.log.Request;
import com.xyz.enterprise.common.log.User;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dao.offerLoggerData;
import com.xyz.offer.sync.search.model.request.offerHeaders;

@Component
public class LoggingUtil {
  private static final org.apache.logging.log4j.Logger LOGGER = LogManager.getLogger("security.logger");

  public static void securityLogging(offerHeaders offerHeaders, String path, String method,
                                     UserPermissionsResult userPermissionsResult, String status, Error error) {

    String hostName = System.getenv(offerConstants.HOSTNAME);// Fetch from environment variables
    if (hostName == null) {
      hostName = offerConstants.offer_SYNC;
    }
    String env = System.getenv(offerConstants.ENV);
    if (offerConstants.STG.equalsIgnoreCase(env)) {
      env = offerConstants.NON_PROD;
    }
    Application application = new Application();
    application.setId(hostName);
    application.setEnvironment(env);
    application.setName(offerConstants.HRP);

    User user = new User();
    if (userPermissionsResult != null) {
      if (userPermissionsResult.getUserId() != null) {
        user.setId(userPermissionsResult.getUserId());
      } else {
        user.setId(offerHeaders.getRequesterId());
      }
      if (userPermissionsResult.getUserPermission() != null
          && userPermissionsResult.getUserPermission().getPermission() != null) {
        Permission permission = getPermission(userPermissionsResult);
        user.setRole(permission);
      } else {
        user.setRole(new Permission());
      }
    } else {
      user.setId(offerHeaders.getRequesterId() != null ? offerHeaders.getRequesterId() : "");
    }

    Request request = new Request();
    request.setId(offerHeaders.getTransactionId());
    request.setMethod(method);
    request.setUrl(path);
    request.setStatus(status);
    if (offerHeaders.getPayLoad() != null) {
      request.setPayLoad(offerHeaders.getPayLoad());
    }

    offerLoggerData offerLoggerData = new offerLoggerData();
    offerLoggerData.setApplication(application);
    offerLoggerData.setUser(user);
    offerLoggerData.setRequest(request);
    if (error == null) {
      offerLoggerData.setMessage(offerConstants.LOG_ACTIVITY_MESSAGE_SUCCESS);
    } else {
      offerLoggerData.setMessage(offerConstants.LOG_ACTIVITY_MESSAGE_EXCEPTION);
    }
    offerLoggerData.setError(error);

    LOGGER.info(offerLoggerData.toString());
  }

  public static Error getError(Exception e) {
    Error error = new Error();
    error.setCode(offerConstants.ERROR_CODE);
    error.setMessage(e.getMessage());
    error.setStackTrace(Arrays.stream(e.getStackTrace()).findFirst().toString());
    return error;
  }

  private static @NotNull Permission getPermission(UserPermissionsResult userPermissionsResult) {
    Permission permission = new Permission();
    permission.setAdmin(userPermissionsResult.getUserPermission().getPermission().getIsAdmin());
    permission.canSendFolio(userPermissionsResult.getUserPermission().getPermission().getCanSendFolio());
    permission.canSendGRU(userPermissionsResult.getUserPermission().getPermission().getCanSendGRU());
    permission.canAccess(userPermissionsResult.getUserPermission().getPermission().getCanAccess());
    permission.canViewPII(userPermissionsResult.getUserPermission().getPermission().getCanViewPII());
    return permission;
  }
}