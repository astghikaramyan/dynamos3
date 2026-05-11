package com.xyz.offer.sync.search.validator;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
public class offerV2ImageComparisonResponseValidator {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerV2ImageComparisonResponseValidator.class);

  public void validate(SyncReservationsRequest currentImgV2, SyncReservationsRequest previousImgV2, String currentImage,
                       String previousImage) {
    List<Error> errors = new ArrayList<>();
    try {
      validateImageComparisonRequest(currentImgV2, previousImgV2, currentImage, previousImage, errors);
    } catch (Exception e) {
      LOGGER.error("Exception while validating the reservation response {} ", ExceptionUtils.getStackTrace(e));
    }
    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  private void validateImageComparisonRequest(SyncReservationsRequest currentImgV2, SyncReservationsRequest previousImgV2,
                                              String currentImage, String previousImage, List<Error> errors) {
    if (null == currentImgV2) {
      String[] image = currentImage.split("#");
      String imageId = image[image.length - 1];
      LOGGER.info("Requested image {} is not available.", imageId);
      prepareError(errors, offerConstants.CURRENT_IMAGE_UNAVAILABLE_ERROR_CODE,
          offerConstants.CURRENT_IMAGE_UNAVAILABLE_ERROR_MESSAGE.replace("{0}", imageId));
    }
    if (null == previousImgV2) {
      LOGGER.info("Previous image not available.");
      prepareError(errors, offerConstants.PREVIOUS_IMAGE_UNAVAILABLE_ERROR_CODE,
          offerConstants.PREVIOUS_IMAGE_UNAVAILABLE_ERROR_MESSAGE);
    }
  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }
}
