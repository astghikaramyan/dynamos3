package com.xyz.offer.sync.rolesAndPermission.exception;

import com.xyz.offer.sync.rolesAndPermission.common.ErrorCodeEnum;

public class HRPException extends RuntimeException {

  private final ErrorCodeEnum errorCode;

  /**
   * FeatureToggleException with message
   *
   * @param message
   * @param errorCode
   */
  public HRPException(ErrorCodeEnum errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }


  /**
   * To provide the error code details
   *
   * @return
   */
  public ErrorCodeEnum getErrorCode() {
    return errorCode;
  }

}
