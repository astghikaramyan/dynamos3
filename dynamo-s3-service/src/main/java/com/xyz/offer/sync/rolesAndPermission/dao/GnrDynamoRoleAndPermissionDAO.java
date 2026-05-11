package com.xyz.offer.sync.rolesAndPermission.dao;

import org.socialsignin.spring.data.dynamodb.repository.EnableScan;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.xyz.offer.sync.rolesAndPermission.model.offerRolePermissionEntity;
import com.xyz.offer.sync.rolesAndPermission.model.offerRolesPermissionIdEntity;

@EnableScan
@Repository
public interface offerDynamoRoleAndPermissionDAO extends
    CrudRepository<offerRolePermissionEntity, offerRolesPermissionIdEntity> {

}
