package com.xyz.offer.sync.search.validator;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;

@Component
public class offerRetrieveValidator {

  @Autowired
  private offerHeaderValidator offerHeaderValidator;

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerRetrieveValidator.class);

  public List<Error> validate(String confirmationNumber, String confirmationDate, String imageId,
                              String type, offerHeaders offerHeaders) {
    List<Error> errors;
    errors = offerHeaderValidator.validate(offerHeaders);
    validateRequest(confirmationNumber, confirmationDate, imageId, type, errors);
    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
    return errors;
  }

  private void validateRequest(String confirmationNumber, String confirmationDate, String imageId,
                               String type, List<Error> errors) {

    if (null != confirmationNumber && StringUtils.isEmpty(confirmationNumber.trim())) {
      LOGGER.info("confirmationNumber was not set.");
      prepareError(errors, offerConstants.CONFIRMATION_NUMBER_NOT_SET_ERROR_CODE,
          offerConstants.CONFIRMATION_NUMBER_NOT_SET_ERROR_MESSAGE);
    }
    if ((null != confirmationDate) && StringUtils.isEmpty(confirmationDate.trim())) {
      LOGGER.info("confirmationDate was not set.");
      prepareError(errors, offerConstants.CONFIRMATION_DATE_NOT_SET_ERROR_CODE,
          offerConstants.CONFIRMATION_DATE_NOT_SET_ERROR_MESSAGE);
    }
    if (StringUtils.isEmpty(imageId) && ("imageId").equals(type)) {
      LOGGER.info("imageId was not set.");
      prepareError(errors, offerConstants.IMAGE_ID_NOT_SET_ERROR_CODE, offerConstants.IMAGE_ID_NOT_SET_ERROR_MESSAGE);
    }
  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }
}
