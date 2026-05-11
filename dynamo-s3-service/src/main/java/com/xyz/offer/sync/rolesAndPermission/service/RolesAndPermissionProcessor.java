package com.xyz.offer.sync.rolesAndPermission.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.rolesAndPermission.dao.offerDynamoRoleAndPermissionDAO;
import com.xyz.offer.sync.rolesAndPermission.model.offerRolePermissionEntity;
import com.xyz.offer.sync.rolesAndPermission.model.offerRolesPermissionIdEntity;
import com.xyz.offer.sync.search.constant.offerConstants;

@Component
public class RolesAndPermissionProcessor {

  public static final String ROLE_MODEL_HEADER = "ROLE";
  public static final String ROLE_SORT_HEADER = "PERMISSION";
  public static final String WEBoffer = "WEBoffer";
  public static final String SEP = "#";

  @Autowired
  private offerDynamoRoleAndPermissionDAO offerDynamoRoleAndPermissionDAO;

  public static String buildPk() {
    return String.join(SEP,
        ROLE_MODEL_HEADER,
        WEBoffer);
  }

  public String getPk() {
    return buildPk();
  }

  public static String buildSk(String role) {

    return String.join(SEP, ROLE_MODEL_HEADER, role);
  }

  public String getSk(String role) {
    return buildSk(role);
  }

  public offerRolePermissionEntity saveRolesAndPermissionToDB(offerRolePermissionEntity offerRolePermissionEntity,
                                                            String role) {
    offerRolesPermissionIdEntity offerRolesPermissionIdEntity = new offerRolesPermissionIdEntity();

    offerRolesPermissionIdEntity.setPk(getPk());
    offerRolesPermissionIdEntity.setSk(getSk(role));
    offerRolePermissionEntity.setofferRolesPermissionIdEntity(offerRolesPermissionIdEntity);
    return offerDynamoRoleAndPermissionDAO.save(offerRolePermissionEntity);
  }

  public void deletePermission(String id) {

    offerRolePermissionEntity offerRolePermissionEntity = new offerRolePermissionEntity();

    offerRolesPermissionIdEntity offerRolesPermissionIdEntity = new offerRolesPermissionIdEntity();
    offerRolesPermissionIdEntity.setPk(offerConstants.ROLE_WEBoffer);
    offerRolesPermissionIdEntity.setSk(getSk(id));
    offerRolePermissionEntity.setofferRolesPermissionIdEntity(offerRolesPermissionIdEntity);
    offerDynamoRoleAndPermissionDAO.delete(offerRolePermissionEntity);
  }
}
