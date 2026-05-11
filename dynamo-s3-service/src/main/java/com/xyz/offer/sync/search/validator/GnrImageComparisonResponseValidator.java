package com.xyz.offer.sync.search.validator;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
public class offerImageComparisonResponseValidator {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerV3ImageComparisonResponseValidator.class);

  public void validate(boolean currentImgV2, boolean previousImgV2, String currentImage,
                       String previousImage, Integer count) {
    List<Error> errors = new ArrayList<>();
    try {
      validateImageComparisonRequest(currentImgV2, previousImgV2, currentImage, previousImage, count, errors);
    } catch (Exception e) {
      LOGGER.error("Exception while validating the reservation response {} ", ExceptionUtils.getStackTrace(e));
    }

    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  private void validateImageComparisonRequest(boolean currentImgV2, boolean previousImgV2,
                                              String currentImage, String previousImage, Integer count, List<Error> errors) {
    if (!currentImgV2 && count != 1) {
      String[] image = currentImage.split("_");
      String imageId = image[image.length - 1];
      LOGGER.info("Requested image <imageId> is not available.");
      prepareError(errors, offerConstants.CURRENT_IMAGE_UNAVAILABLE_ERROR_CODE,
          offerConstants.CURRENT_IMAGE_UNAVAILABLE_ERROR_MESSAGE.replace("{0}", imageId));
    }
    if (!previousImgV2 && count != 1) {
      LOGGER.info("No change to display");
      prepareError(errors, offerConstants.PREVIOUS_IMAGE_UNAVAILABLE_ERROR_CODE,
          offerConstants.PREVIOUS_IMAGE_UNAVAILABLE_ERROR_MESSAGE);
    }
    if (count == 1) {
      LOGGER.info("Unknown error during comparison.");
      prepareError(errors, offerConstants.PROCESSOR_FAILURE_ERROR_CODE,
          offerConstants.PROCESSOR_FAILURE_ERROR_MESSAGE);
    }

  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }
}
