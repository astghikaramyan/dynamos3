package com.xyz.offer.sync.kafka.util;

public class CCUtil {
  public static String getLast4(String cc) {
    if (cc == null || cc.length() < 4) {
      return null;
    }
    return cc.substring(cc.length() - 4);
  }
}
