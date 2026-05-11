package com.xyz.offer.sync.search.validator;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.searchConstants.ApiHeaders;

@Component
public class offerHeaderValidator {

  public List<Error> validate(offerHeaders offerHeaders) {
    List<Error> errors = new ArrayList<>();

    if (StringUtils.isBlank(offerHeaders.getChannelId())) {
      addError(errors, ApiHeaders.xyz_CHANNEL_ID + " is required");
    }

    return errors;
  }

  private void addError(List<Error> errors, String message) {
    errors.add(new Error(offerConstants.GET_DATA_VALIDATION_ERROR_MESSAGE, message));
  }

  public List<Error> validatePingToken(offerHeaders offerHeaders, List<Error> errors) {
    if (StringUtils.isBlank(offerHeaders.getxyzPingToken())) {
      addError(errors, ApiHeaders.X_xyz_PING_TOKEN + " is required");
    }
    return errors;
  }
}
