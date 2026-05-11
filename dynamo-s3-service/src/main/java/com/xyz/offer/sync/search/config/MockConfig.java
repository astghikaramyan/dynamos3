package com.xyz.offer.sync.search.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Configuration
public class MockConfig {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(MockConfig.class);

  @Bean(name = "res-SearchObjectMapper")
  ObjectMapper offerObjectMapper() {
    return new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .registerModule(new JavaTimeModule());
  }

  private Map<String, String> loadMock(String fileName) {
    Map<String, String> map = new HashMap<>();
    BufferedReader br = null;
    InputStream is = null;
    SynchronizeReservation syncRes;
    try {
      ClassLoader classloader = Thread.currentThread().getContextClassLoader();
      is = classloader.getResourceAsStream(fileName);
      br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
      String line = null;
      while ((line = br.readLine()) != null) {
        String[] str = line.split(",", 2);
        if (str.length > 0) {
          if (str[0] != null && str[1] != null) {
            map.put(str[0], str[1]);
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while loading Mocks {} ", ExceptionUtils.getStackTrace(e));
    } finally {
      try {
        if (br != null) {
          br.close();
        }
        if (is != null) {
          is.close();
        }
      } catch (Exception e) {
        LOGGER.error("Exception while closing the resources {} ", ExceptionUtils.getStackTrace(e));
      }
      return map;
    }
  }

  @Bean(name = "loadMocks")
  public Map<String, String> loadMocks() {
    Map<String, String> loadMocksMap = new HashMap<>();
    Map<String, String> v3Map = loadMock("v3Mock.csv");
    Map<String, String> v2Map = loadMock("v2Mock.csv");
    loadMocksMap.putAll(v3Map);
    loadMocksMap.putAll(v2Map);
    return loadMocksMap;
  }

  @Bean(name = "loadV3Mock")
  public Map<String, SynchronizeReservation> loadV3Mocks() {
    Map<String, SynchronizeReservation> reservationMap = new HashMap<>();
    BufferedReader br = null;
    InputStream is = null;
    SynchronizeReservation syncRes;
    try {
      ClassLoader classloader = Thread.currentThread().getContextClassLoader();
      is = classloader.getResourceAsStream("v3Mock.csv");
      br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
      String line = null;
      while ((line = br.readLine()) != null) {
        String[] str = line.split(",", 2);
        if (str.length > 0) {
          if (str[0] != null && str[1] != null) {
            syncRes = offerObjectMapper().readValue(str[1], SynchronizeReservation.class);
            reservationMap.put(str[0], syncRes);
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while loading V3 mocks {} ", ExceptionUtils.getStackTrace(e));
    } finally {
      try {
        if (br != null) {
          br.close();
        }
        if (is != null) {
          is.close();
        }
      } catch (Exception e) {
        LOGGER.error("Exception while closing the resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return reservationMap;

  }

  @Bean(name = "loadV2Mock")
  public Map<String, SyncReservationsRequest> loadV2Mocks() {
    Map<String, SyncReservationsRequest> reservationMap = new HashMap<>();
    BufferedReader br = null;
    InputStream is = null;
    SyncReservationsRequest syncRes;
    try {
      ClassLoader classloader = Thread.currentThread().getContextClassLoader();
      is = classloader.getResourceAsStream("v2Mock.csv");
      br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
      String line = null;
      while ((line = br.readLine()) != null) {
        String[] str = line.split(",", 2);
        if (str.length > 0) {
          if (str[0] != null && str[1] != null) {
            syncRes = offerObjectMapper().readValue(str[1], SyncReservationsRequest.class);
            reservationMap.put(str[0], syncRes);
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while loading V3 mocks {} ", ExceptionUtils.getStackTrace(e));
    } finally {
      try {
        if (br != null) {
          br.close();
        }
        if (is != null) {
          is.close();
        }
      } catch (Exception e) {
        LOGGER.error("Exception while closing the resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return reservationMap;
  }
}
