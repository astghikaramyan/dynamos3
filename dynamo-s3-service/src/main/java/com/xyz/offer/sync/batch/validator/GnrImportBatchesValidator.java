package com.ihg.offer.sync.batch.validator;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ihg.offer.sync.batch.constants.BatchConstants;
import com.ihg.offer.sync.search.exception.Error;
import com.ihg.offer.sync.search.exception.ValidationException;
import com.ihg.offer.sync.search.logging.IhgLoggerFactory;
import com.ihg.offer.sync.search.model.request.offerHeaders;
import com.ihg.offer.sync.search.validator.offerHeaderValidator;

@Component
public class offerImportBatchesValidator {

  @Autowired
  private offerHeaderValidator offerHeaderValidator;

  private static final Logger LOGGER = IhgLoggerFactory.getLogger(offerImportBatchesValidator.class);

  public List<Error> validate(String fromDate, String toDate, offerHeaders offerHeaders) {
    List<Error> errors = new ArrayList<>();
    errors = offerHeaderValidator.validate(offerHeaders);
    validateRequest(fromDate, toDate, errors);
    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
    return errors;
  }

  private void validateRequest(String fromDate, String toDate, List<Error> errors) {

    if (null != fromDate && StringUtils.isEmpty(fromDate.trim())) {
      LOGGER.info("fromDate was not set.");
      prepareError(errors, BatchConstants.FROM_DATE_NOT_SET_ERROR_CODE, BatchConstants.FROM_DATE_NOT_SET_ERROR_MESSAGE);
    }
    if ((null != toDate) && StringUtils.isEmpty(toDate.trim())) {
      LOGGER.info("toDate was not set.");
      prepareError(errors, BatchConstants.TO_DATE_NOT_SET_ERROR_CODE, BatchConstants.TO_DATE_NOT_SET_ERROR_MESSAGE);
    }
  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }

}
