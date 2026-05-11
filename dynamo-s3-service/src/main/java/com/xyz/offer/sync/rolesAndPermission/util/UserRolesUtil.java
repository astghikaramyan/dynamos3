package com.xyz.offer.sync.rolesAndPermission.util;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.xyz.offer.sync.rolesAndPermission.common.Permission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;
import com.xyz.offer.sync.rolesAndPermission.model.OpenIDResponse;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

public class UserRolesUtil {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(UserRolesUtil.class);

  public static List<String> extractRoles(OpenIDResponse openIDResponse) {
    LOGGER.info("Extracting Roles");
    if (openIDResponse == null || openIDResponse.getRoles() == null) {
      return List.of();
    }
    List<String> filteredRoles = openIDResponse.getRoles().stream()
        .map(role -> role.split("@")[0]) // Extract role name before @xyz
        .collect(Collectors.toList());
    LOGGER.info("Role filtered!!: {}", filteredRoles);
    return filteredRoles;
  }

  public static Permission getPermissionForRole(String role, RolePermissions rolePermissions) {
    if (rolePermissions == null || rolePermissions.isEmpty()) {
      LOGGER.info("Role Permissions are empty");
      return null;
    }
    //Match the roles from openID response with the roles in the DynamoDB
    for (RolePermission rolePermission : rolePermissions) {
      if (rolePermission.getRole().equalsIgnoreCase(role)) {
        LOGGER.info("Role MATCHED!!: {} has permission: {}", role, rolePermission.getPermission());
        return rolePermission.getPermission();
      }
    }

    return null;
  }

  public static List<String> extractACLs(List<String> roles) {
    if (roles == null) {
      return List.of();
    }
    if (roles.stream().allMatch(role -> role.split("/")[2].equals("*"))) {
      return List.of("ALL");
    }
    Pattern pattern = Pattern.compile("@xyz/\\*/([^/]+)");
    return roles.stream()
        .flatMap(role -> {
          Matcher matcher = pattern.matcher(role);
          if (matcher.find()) {
            String[] parts = role.split("/");
            return List.of(parts).subList(2, parts.length).stream();
          }
          return java.util.stream.Stream.empty();
        })
        .collect(Collectors.toList());
  }

  public static String cleanJson(String jsonString) {
    return jsonString.replace("\\\"", "\"");
  }

  public static void main(String[] args) {
    String jsonString = "{\"instant\":{\"epochSecond\":1731415802,\"nanoOfSecond\":943111500},"
        + "\"thread\":\"http-nio-8080-exec-2\",\"level\":\"INFO\",\"loggerName\":\"security.logger\","
        + "\"message\":\"User successfully logged in\",\"endOfBatch\":false,\"loggerFqcn\":"
        + "\"org.apache.logging.log4j.spi.AbstractLogger\",\"threadId\":60,\"threadPriority\":5,"
        + "\"timestamp\":\"2024-11-12T18:20:02.943+0530\",\"application\":\"{\\\"id\\\":\\\"offer-sync\\\","
        + "\\\"name\\\":\\\"hrp\\\",\\\"environment\\\":\\\"int\\\"}\",\"user\":\"{\\\"id\\\":\\\"WSxyz00CHL\\\","
        + "\\\"role\\\":\\\"customer\\\"}\",\"request\":\""
        + "{\\\"id\\\":\\\"multiroom.cart.create_reservation.pnc.error\\\",\\\"url\\\":\\\"/60739558/2023-02-08\\\","
        + "\\\"method\\\":\\\"GET\\\",\\\"status\\\":\\\"200\\\"}\",\"error\":\"null\"}";
    String cleanedJson = cleanJson(jsonString);
    LOGGER.info("cleanedJson: {}", cleanedJson);
  }
}

