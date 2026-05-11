package com.xyz.offer.sync.search.exception;

import java.util.List;

public class CRUException extends RuntimeException {

  private List<Error> errorList;

  public CRUException(List<Error> list) {
    errorList = list;
  }

  public List<Error> getErrorList() {
    return errorList;
  }

  @Override
  public String getMessage() {
    return "CRU exception";
  }
}
