package com.xyz.offer.sync.search.exception;

import java.util.List;

public class ValidationException extends RuntimeException {
  private List<Error> errorList;

  public ValidationException(List<Error> list) {
    errorList = list;
  }

  public List<Error> getErrorList() {
    return errorList;
  }

  @Override
  public String getMessage() {
    return "Validation exception";
  }

}
