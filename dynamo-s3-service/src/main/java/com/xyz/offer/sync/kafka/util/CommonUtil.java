package com.xyz.offer.sync.kafka.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CommonUtil {
  private static final Logger LOGGER = LoggerFactory.getLogger(CommonUtil.class);

  private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

  public long calculateTTL(String checkoutDate) {
    try {
      if (StringUtils.isNoneBlank(checkoutDate)) {
        LocalDate date = LocalDate.parse(checkoutDate, formatter);
        date = date.plusYears(2);
        return date.toEpochSecond(LocalTime.NOON, ZoneOffset.UTC);
      }
    } catch (Exception e) {
      LOGGER.error("Failed to calculateTTL for checkoutDate {} ", checkoutDate);
      LOGGER.error("Failed to calculateTTL for checkoutDate {} ", ExceptionUtils.getStackTrace(e));
      throw e;
    }
    return 0L;
  }
}
