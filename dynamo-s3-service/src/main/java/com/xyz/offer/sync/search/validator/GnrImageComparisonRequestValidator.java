package com.xyz.offer.sync.search.validator;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;

@Component
public class offerImageComparisonRequestValidator {

  @Autowired
  offerHeaderValidator offerHeaderValidator;
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerImageComparisonRequestValidator.class);

  public void validate(offerHeaders offerHeaders, String confirmationNumber, String confirmationDate, String imageId) {
    List<Error> errors = new ArrayList<>();
    errors = offerHeaderValidator.validate(offerHeaders);
    validateImageComparisonRequest(confirmationNumber, confirmationDate, imageId, errors);

    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  private void validateImageComparisonRequest(String confirmationNumber, String confirmationDate, String imageId,
                                              List<Error> errors) {
    //Scenario 1: Confirmation number is blank
    if (StringUtils.isBlank(confirmationNumber.trim()) || "null".equals(confirmationNumber)) {
      LOGGER.info("Missing confirmation number.");
      prepareError(errors, offerConstants.CONFIRMATION_NUMBER_NOT_SET_ERROR_CODE,
          offerConstants.CONFIRMATION_NUMBER_NOT_SET_ERROR_MESSAGE);
    }


  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }

}
