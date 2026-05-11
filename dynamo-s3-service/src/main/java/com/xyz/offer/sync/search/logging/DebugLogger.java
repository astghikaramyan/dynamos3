package com.xyz.offer.sync.search.logging;

import org.slf4j.Logger;
import org.slf4j.Marker;

public class DebugLogger implements Logger {

  private Logger logger;

  public DebugLogger(final Logger logger) {
    this.logger = logger;
  }

  @Override
  public String getName() {
    return logger.getName();
  }

  @Override
  public boolean isTraceEnabled() {
    return logger.isTraceEnabled();
  }

  @Override
  public void trace(final String msg) {
    logger.trace(msg);
  }

  @Override
  public void trace(final String format, final Object arg) {
    logger.trace(format, arg);
  }

  @Override
  public void trace(final String format, final Object arg1, final Object arg2) {
    logger.trace(format, arg1, arg2);
  }

  @Override
  public void trace(final String format, final Object... arguments) {
    logger.trace(format, arguments);
  }

  @Override
  public void trace(final String msg, final Throwable t) {
    logger.trace(msg, t);
  }

  @Override
  public boolean isTraceEnabled(final Marker marker) {
    return logger.isTraceEnabled(marker);
  }

  @Override
  public void trace(final Marker marker, final String msg) {
    logger.trace(marker, msg);
  }

  @Override
  public void trace(final Marker marker, final String format, final Object arg) {
    logger.trace(marker, format, arg);
  }

  @Override
  public void trace(final Marker marker, final String format, final Object arg1, final Object arg2) {
    logger.trace(marker, format, arg1, arg2);
  }

  @Override
  public void trace(final Marker marker, final String format, final Object... argArray) {
    logger.trace(marker, format, argArray);
  }

  @Override
  public void trace(final Marker marker, final String msg, final Throwable t) {
    logger.trace(marker, msg, t);
  }

  @Override
  public boolean isDebugEnabled() {
    if (DebugSwitchHolder.isDebugEnabled()) {
      return true;
    }
    return logger.isDebugEnabled();
  }

  @Override
  public void debug(final String msg) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(msg);
      return;
    }
    logger.debug(msg);
  }

  @Override
  public void debug(final String format, final Object arg) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(format, arg);
      return;
    }
    logger.debug(format, arg);
  }

  @Override
  public void debug(final String format, final Object arg1, final Object arg2) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(format, arg1, arg2);
      return;
    }
    logger.debug(format, arg1, arg2);
  }

  @Override
  public void debug(final String format, final Object... arguments) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(format, arguments);
      return;
    }
    logger.debug(format, arguments);
  }

  @Override
  public void debug(final String msg, final Throwable t) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(msg, t);
      return;
    }
    logger.debug(msg, t);
  }

  @Override
  public boolean isDebugEnabled(final Marker marker) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      return true;
    }
    return logger.isDebugEnabled(marker);
  }

  @Override
  public void debug(final Marker marker, final String msg) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(marker, msg);
      return;
    }
    logger.debug(marker, msg);
  }

  @Override
  public void debug(final Marker marker, final String format, final Object arg) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(marker, format, arg);
      return;
    }
    logger.debug(marker, format, arg);
  }

  @Override
  public void debug(final Marker marker, final String format, final Object arg1, final Object arg2) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(marker, format, arg1, arg2);
      return;
    }
    logger.debug(marker, format, arg1, arg2);
  }

  @Override
  public void debug(final Marker marker, final String format, final Object... arguments) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(marker, format, arguments);
      return;
    }
    logger.debug(marker, format, arguments);
  }

  @Override
  public void debug(final Marker marker, final String msg, final Throwable t) {
    if (DebugSwitchHolder.isDebugEnabled()) {
      logger.info(marker, msg, t);
      return;
    }
    logger.debug(marker, msg, t);
  }

  @Override
  public boolean isInfoEnabled() {
    return logger.isInfoEnabled();
  }

  @Override
  public void info(final String msg) {
    logger.info(msg);
  }

  @Override
  public void info(final String format, final Object arg) {
    logger.info(format, arg);
  }

  @Override
  public void info(final String format, final Object arg1, final Object arg2) {
    logger.info(format, arg1, arg2);
  }

  @Override
  public void info(final String format, final Object... arguments) {
    logger.info(format, arguments);
  }

  @Override
  public void info(final String msg, final Throwable t) {
    logger.info(msg, t);
  }

  @Override
  public boolean isInfoEnabled(final Marker marker) {
    return logger.isInfoEnabled(marker);
  }

  @Override
  public void info(final Marker marker, final String msg) {
    logger.info(marker, msg);
  }

  @Override
  public void info(final Marker marker, final String format, final Object arg) {
    logger.info(marker, format, arg);
  }

  @Override
  public void info(final Marker marker, final String format, final Object arg1, final Object arg2) {
    logger.info(marker, format, arg1, arg2);
  }

  @Override
  public void info(final Marker marker, final String format, final Object... arguments) {
    logger.info(marker, format, arguments);
  }

  @Override
  public void info(final Marker marker, final String msg, final Throwable t) {
    logger.info(marker, msg, t);
  }

  @Override
  public boolean isWarnEnabled() {
    return logger.isWarnEnabled();
  }

  @Override
  public void warn(final String msg) {
    logger.warn(msg);
  }

  @Override
  public void warn(final String format, final Object arg) {
    logger.warn(format, arg);
  }

  @Override
  public void warn(final String format, final Object... arguments) {
    logger.warn(format, arguments);
  }

  @Override
  public void warn(final String format, final Object arg1, final Object arg2) {
    logger.warn(format, arg1, arg2);
  }

  @Override
  public void warn(final String msg, final Throwable t) {
    logger.warn(msg, t);
  }

  @Override
  public boolean isWarnEnabled(final Marker marker) {
    return logger.isWarnEnabled(marker);
  }

  @Override
  public void warn(final Marker marker, final String msg) {
    logger.warn(marker, msg);
  }

  @Override
  public void warn(final Marker marker, final String format, final Object arg) {
    logger.warn(marker, format, arg);
  }

  @Override
  public void warn(final Marker marker, final String format, final Object arg1, final Object arg2) {
    logger.warn(marker, format, arg1, arg2);
  }

  @Override
  public void warn(final Marker marker, final String format, final Object... arguments) {
    logger.warn(marker, format, arguments);
  }

  @Override
  public void warn(final Marker marker, final String msg, final Throwable t) {
    logger.warn(marker, msg, t);
  }

  @Override
  public boolean isErrorEnabled() {
    return logger.isErrorEnabled();
  }

  @Override
  public void error(final String msg) {
    logger.error(msg);
  }

  @Override
  public void error(final String format, final Object arg) {
    logger.error(format, arg);
  }

  @Override
  public void error(final String format, final Object arg1, final Object arg2) {
    logger.error(format, arg1, arg2);
  }

  @Override
  public void error(final String format, final Object... arguments) {
    logger.error(format, arguments);
  }

  @Override
  public void error(final String msg, final Throwable t) {
    logger.error(msg, t);
  }

  @Override
  public boolean isErrorEnabled(final Marker marker) {
    return logger.isErrorEnabled(marker);
  }

  @Override
  public void error(final Marker marker, final String msg) {
    logger.error(marker, msg);
  }

  @Override
  public void error(final Marker marker, final String format, final Object arg) {
    logger.error(marker, format, arg);
  }

  @Override
  public void error(final Marker marker, final String format, final Object arg1, final Object arg2) {
    logger.error(marker, format, arg1, arg2);
  }

  @Override
  public void error(final Marker marker, final String format, final Object... arguments) {
    logger.error(marker, format, arguments);
  }

  @Override
  public void error(final Marker marker, final String msg, final Throwable t) {
    logger.error(marker, msg, t);
  }
}
