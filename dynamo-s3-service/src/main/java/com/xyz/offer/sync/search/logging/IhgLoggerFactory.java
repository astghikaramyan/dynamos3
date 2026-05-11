package com.xyz.offer.sync.search.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class xyzLoggerFactory {

  private xyzLoggerFactory() {
  }

  public static Logger getLogger(String name) {
    return new DebugLogger(LoggerFactory.getLogger(name));
  }

  public static Logger getLogger(Class clazz) {
    return new DebugLogger(LoggerFactory.getLogger(clazz));
  }
}
