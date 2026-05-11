package com.xyz.offer.sync.search.logging;

import java.util.Optional;

public final class DebugSwitchHolder {

  private DebugSwitchHolder() {
  }

  private static final ThreadLocal<Boolean> DEBUG_SWITCH = new ThreadLocal<>();

  public static void initTransaction(boolean switchValue) {
    DEBUG_SWITCH.set(switchValue);
  }

  public static boolean isDebugEnabled() {
    return Optional.ofNullable(DEBUG_SWITCH)
        .map(ThreadLocal::get)
        .orElse(false);
  }
}
