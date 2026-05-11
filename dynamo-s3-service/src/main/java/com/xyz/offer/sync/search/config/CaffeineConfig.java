package com.xyz.offer.sync.search.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;

@Configuration
public class CaffeineConfig {

  @Value("${caffeine.config.expirationtime:60}")
  long expirationTime;

  @Value("${role.permission.caffeine.config.initialcapacity:100}")
  int rolePermissionInitialCapacity;
  @Value("${role.permission.caffeine.config.maxsize:10000}")
  long rolePermissionMaxSize;
  @Value("${role.permission.caffeine.config.expirationtime:15}")
  long rolePermissionExpirationTime;

  @Bean
  public Caffeine caffeineCache() {

    return Caffeine.newBuilder()
        .expireAfterAccess(expirationTime, TimeUnit.MINUTES)
        .recordStats();
  }

  @Bean
  @Primary
  @Qualifier("caffeineCacheManager")
  public CacheManager caffeineCacheManager(Caffeine caffeineCache) {
    CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager("currency_cache");
    caffeineCacheManager.setCaffeine(caffeineCache);
    return caffeineCacheManager;
  }

  @Bean
  public Cache<String, RolePermissions> rolePermissionsCache() {

    return Caffeine.newBuilder()
        .initialCapacity(rolePermissionInitialCapacity)
        .maximumSize(rolePermissionMaxSize)
        .expireAfterWrite(rolePermissionExpirationTime, TimeUnit.MINUTES)
        .recordStats()
        .build();
  }
}
