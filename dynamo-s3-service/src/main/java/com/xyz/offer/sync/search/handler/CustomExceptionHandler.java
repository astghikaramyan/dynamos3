package com.xyz.offer.sync.search.handler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.CRUException;
import com.xyz.offer.sync.search.exception.ErrorResponse;
import com.xyz.offer.sync.search.exception.ValidationException;

@ControllerAdvice
public class CustomExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler({ValidationException.class})
  public ResponseEntity<Object> handleValidationException(ValidationException ex, WebRequest request) {
    ErrorResponse response = new ErrorResponse();
    response.setErrors(ex.getErrorList());
    response.setCode(offerConstants.DATA_VALIDATION_ERROR_CODE);
    response.setSource(offerConstants.SOURCE);
    response.setMessage(offerConstants.GET_DATA_VALIDATION_ERROR_MESSAGE);

    return ResponseEntity.badRequest().body(response);
  }

  @ExceptionHandler({CRUException.class})
  public ResponseEntity<Object> handleValidationException(CRUException ex, WebRequest request) {
    ErrorResponse response = new ErrorResponse();
    response.setErrors(ex.getErrorList());
    response.setCode(offerConstants.CRU_ERROR_CODE);
    response.setSource(offerConstants.SOURCE);
    response.setMessage(offerConstants.CRU_VALIDATION_ERROR_MESSAGE);

    return ResponseEntity.badRequest().body(response);
  }
}
