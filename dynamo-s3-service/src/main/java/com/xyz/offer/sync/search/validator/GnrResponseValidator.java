package com.xyz.offer.sync.search.validator;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ErrorResponse;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.offerReservationResponse;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;

@Component
public class offerResponseValidator {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerResponseValidator.class);

  public void validateSearchResponse(offerReservationResponse reservationResponse) {
    List<Error> errors = new ArrayList<>();
    validateResponse(reservationResponse, errors);

    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  public void validateRetrieveResponse(offerReservationRetrieveResponse reservationResponse) {
    List<Error> errors = new ArrayList<>();
    if (null == reservationResponse) {
      prepareError(errors, offerConstants.NO_RESERVATION_CODE,
          offerConstants.NO_RESERVATION_MESSAGE);
    }

    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  private void validateResponse(offerReservationResponse reservationResponse, List<Error> errors) {

    Integer numberResultsFound = 0;
    if (null != reservationResponse) {
      numberResultsFound = reservationResponse.getNumberResultsFound();
    }
    //Scenario 1: Search results are too large
    if (null == reservationResponse) {
      LOGGER.info("Reservation Unavailable");
      prepareError(errors, offerConstants.NO_RESERVATION_CODE,
          offerConstants.NO_RESERVATION_MESSAGE);
    } else {
      if (null != numberResultsFound && numberResultsFound > 900) {
        LOGGER.info("Number of results is {} which is greater than 900 ", numberResultsFound);
        prepareError(errors, offerConstants.NO_OF_RESULTS_EXCEEDS_NINE_HUNDRED_ERROR_CODE,
            offerConstants.NO_OF_RESULTS_EXCEEDS_NINE_HUNDRED_ERROR_MESSAGE);
      }
      //Scenario 1: No records found
      if (null != numberResultsFound && numberResultsFound == 0) {
        LOGGER.info("Number of results is {}  ", numberResultsFound);
        prepareError(errors, offerConstants.NO_RECORDS_FOUND_ERROR_CODE,
            offerConstants.NO_RECORDS_FOUND_ERROR_MESSAGE);
      }
    }
  }

  public void validateUserPermissionResponse(Object resultObject) {
    List<Error> errors = new ArrayList<>();
    if (null == resultObject) {
      prepareError(errors, offerConstants.INVALID_ROLE_ERROR_CODE,
          offerConstants.INVALID_ROLE_ERROR_MESSAGE);
    } else if (resultObject instanceof ErrorResponse) {
      ErrorResponse response = (ErrorResponse) resultObject;
      if (response.getErrors() != null && !response.getErrors().isEmpty()) {
        errors = response.getErrors();
        if (!errors.isEmpty()) {
          throw new ValidationException(errors);
        }
      }
    }
  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }
}