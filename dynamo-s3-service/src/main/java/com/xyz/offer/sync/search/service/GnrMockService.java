package com.xyz.offer.sync.search.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dao.offerMockDAO;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.offerReservationResponse;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;
import com.xyz.offer.sync.search.validator.offerResponseValidator;
import com.xyz.offer.sync.search.validator.offerV2ImageComparisonResponseValidator;
import com.xyz.offer.sync.search.validator.offerV3ImageComparisonResponseValidator;

@Service
@Profile("!dev")
public class offerMockService {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerService.class);

  private offerMockDAO offerMockDAO;
  private offerResponseValidator offerResponseValidator;
  private offerV3ImageComparisonResponseValidator imageValidator;

  @Qualifier("offerObjectMapper")
  private ObjectMapper mapper;

  @Autowired
  private Map<String, SyncReservationsRequest> loadV2Mock;

  @Autowired
  private offerV2ImageComparisonResponseValidator validatorV2;

  @Autowired
  private Map<String, SynchronizeReservation> loadV3Mock;

  @Autowired
  private offerV3ImageComparisonResponseValidator validatorV3;

  @Autowired
  private CurrencyService currencyService;

  @Autowired
  public offerMockService(final offerMockDAO offerMockDAO, final offerResponseValidator offerResponseValidator,
                        final offerV3ImageComparisonResponseValidator imageValidator,
                        final CurrencyService currencyService
  ) {

    this.offerMockDAO = offerMockDAO;
    this.offerResponseValidator = offerResponseValidator;
    this.imageValidator = imageValidator;
    this.currencyService = currencyService;
  }

  public offerReservationResponse findReservations(String xyzTransactionId) throws IOException {
    String response = offerMockDAO.findReservations(xyzTransactionId);
    ObjectMapper mapper = new ObjectMapper();
    offerReservationResponse offerRes = null;
    try {
      if (null != response) {
        offerRes = mapper.readValue(response, offerReservationResponse.class);
      }
    } catch (IOException e) {
      LOGGER.error("Error finding Reservations ", e);
    }
    return offerRes;
  }

  public offerReservationRetrieveResponse retrieveReservations(String xyzTransactionId) {
    String response = offerMockDAO.retrieveReservations(xyzTransactionId);
    ObjectMapper mapper = new ObjectMapper();
    offerReservationRetrieveResponse offerRes = null;
    try {
      if (null != response) {
        offerRes = mapper.readValue(response, offerReservationRetrieveResponse.class);
      }
    } catch (IOException e) {
      LOGGER.error("Error retrieving Reservation ", e);
    }
    currencyService.setUsdCurrency(offerRes);

    return offerRes;
  }

  public offerReservationResponse prepareResponse(String xyzTransactionId) {
    offerReservationResponse offerResponse = null;
    List<Error> errors = new ArrayList<>();
    try {
      if (StringUtils.contains(xyzTransactionId, "rrt")) {
        xyzTransactionId = "MultiSegV2V3";
      }
      offerResponse = findReservations(xyzTransactionId);
      if (((null == offerResponse) || (null != offerResponse.getNumberResultsFound()
          && (offerResponse.getNumberResultsFound() > 900
          || offerResponse.getNumberResultsFound() == 0))) && CollectionUtils.isEmpty(errors)) {
        offerResponseValidator.validateSearchResponse(offerResponse);
      }
    } catch (ValidationException e) {
      if (e.getErrorList() != null && e.getErrorList().isEmpty()) {
        errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      }
      LOGGER.error("Exception  while searching the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(e.getErrorList());
    } catch (Exception e) {
      errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      LOGGER.error("Exception  while searching the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(errors);
    }
    return offerResponse;
  }

  public ChangeLog compareReservations(String confirmationNumber, String confirmationDate, String imageId,
                                       String xyzTransactionId) {
    String currentImage = "";
    String previousImage = "";
    ChangeLog compare = null;

    if (StringUtils.isNotBlank(confirmationNumber.trim()) && StringUtils.isNotBlank(confirmationDate.trim())
        && StringUtils.isNotBlank(imageId.trim())) {
      currentImage = confirmationNumber.concat("#").concat(confirmationDate).concat("#").concat(imageId);
      previousImage = confirmationNumber.concat("#").concat(confirmationDate).concat("#")
          .concat(String.valueOf(Integer.parseInt(imageId) - 1));
    }
    if ("V2".equals(xyzTransactionId)) {
      SyncReservationsRequest currentImgV2 = loadV2Mock.get(currentImage);
      SyncReservationsRequest previoiusImgV2 = loadV2Mock.get(previousImage);
      validatorV2.validate(currentImgV2, previoiusImgV2, currentImage, previousImage);
    } else if ("V3".equals(xyzTransactionId)) {
      SynchronizeReservation currentImgV2 = loadV3Mock.get(currentImage);
      SynchronizeReservation previoiusImgV2 = loadV3Mock.get(previousImage);
      validatorV3.validate(currentImgV2, previoiusImgV2, currentImage, previousImage, 0);
    }
    try {
      compare = offerMockDAO.compare(currentImage, previousImage, xyzTransactionId);
      LOGGER.info("Image Difference Log {}", compare);
    } catch (Exception e) {
      imageValidator.validate(null, null, "", "", 1);
    }
    return compare;
  }

  public Object getUserPermissions(String xyzPingToken, offerHeaders offerHeaders) throws IOException {
    Object response = offerMockDAO.getUserPermissions(xyzPingToken, offerHeaders);
    offerResponseValidator.validateUserPermissionResponse(response);
    return response;
  }

  public Object lookupCRU(String xyzPingToken, RequestMetadata metadata) {
    return offerMockDAO.lookupCRU(xyzPingToken, metadata);
  }
}
