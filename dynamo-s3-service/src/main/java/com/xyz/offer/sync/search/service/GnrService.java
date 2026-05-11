package com.xyz.offer.sync.search.service;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.kafka.dao.offerDynamoDAO;
import com.xyz.offer.sync.rolesAndPermission.common.Permission;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.dao.offerChangeLogDAO;
import com.xyz.offer.sync.search.dao.offerRetrieveDao;
import com.xyz.offer.sync.search.dao.offerSearchDao;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.EnrollmentResponse;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;
import com.xyz.offer.sync.search.model.response.offerReservationResponse;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;
import com.xyz.offer.sync.search.model.response.TapReservationResponse;
import com.xyz.offer.sync.search.searchUtil.ExecutionPlan;
import com.xyz.offer.sync.search.searchUtil.QueryAnalyzer;
import com.xyz.offer.sync.search.util.DynamoCommonUtil;
import com.xyz.offer.sync.search.util.DynamoImageComparisonUtil;
import com.xyz.offer.sync.search.util.offerSearchDto;
import com.xyz.offer.sync.search.util.offerSearchUtil;
import com.xyz.offer.sync.search.util.MaskingUtil;
import com.xyz.offer.sync.search.util.S3CommonUtil;
import com.xyz.offer.sync.search.validator.offerImageComparisonResponseValidator;
import com.xyz.offer.sync.search.validator.offerResponseValidator;
import com.xyz.offer.sync.search.validator.offerValidator;

@Service
@Profile("!dev")
public class offerService {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerService.class);
  private static final String START_DATE = "startDate";
  private static final String END_DATE = "endDate";

  private offerResponseValidator offerResponseValidator;

  @Autowired
  private offerSearchUtil offerSearchUtil;

  @Autowired
  private offerDynamoDAO offerDynamoDAO;

  @Autowired
  private offerSearchDao offerSearchDao;

  @Autowired
  private offerRetrieveDao offerRetrieveDao;

  @Autowired
  private CurrencyService currencyService;

  @Autowired
  private ObjectMapper offerObjectMapper;

  @Autowired
  private offerChangeLogDAO offerChangeLogDAO;

  @Autowired
  private S3CommonUtil s3CommonUtil;

  @Autowired
  private offerImageComparisonResponseValidator imageComparisonResponseValidator;

  @Autowired
  private DynamoImageComparisonUtil dynamoImageComparisonUtil;
  private offerValidator offerValidator;

  @Autowired
  private DynamoCommonUtil dynamoCommonUtil;

  @Autowired
  MaskingUtil maskingUtil;

  @Autowired
  public offerService(@Qualifier("offerObjectMapper") ObjectMapper mapper,
                    final offerResponseValidator offerResponseValidator, offerValidator offerValidator) {

    this.offerResponseValidator = offerResponseValidator;
    this.offerObjectMapper = mapper;
    this.offerValidator = offerValidator;
  }

  public static String getSearchCriteria(Object obj) {
    String searchCriteria = StringUtils.EMPTY;
    try {
      Method[] methods = obj.getClass().getMethods();
      for (Method m : methods) {
        if (m.getName().startsWith(offerConstants.GET) && !m.getName().startsWith(offerConstants.GET_CLASS)) {
          String value = (String) m.invoke(obj);
          if (StringUtils.isNotBlank(value)) {
            if (StringUtils.isBlank(searchCriteria)) {
              searchCriteria = m.getName().substring(3) + offerConstants.SEP_VAL + value;
            } else {
              searchCriteria = searchCriteria + offerConstants.AND + m.getName().substring(3)
                  + offerConstants.SEP_VAL + value;

            }
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while preparing the searchCriteria {} ", ExceptionUtils.getStackTrace(e));
    }
    return searchCriteria;
  }

  private String getRetrieveCriteria(String confirmationNumber, String confirmationDate, String imageId) {
    String retrieveCriteria = StringUtils.EMPTY;
    retrieveCriteria = offerConstants.SEARCH_CRITERIA_WITH_OUT_IMAGE_ID.replace("{0}", confirmationNumber);
    if (StringUtils.isNotBlank(confirmationDate)) {
      retrieveCriteria = retrieveCriteria.replace("{1}", confirmationDate);
    }
    if (StringUtils.isNotBlank(imageId)) {
      retrieveCriteria = retrieveCriteria.replace("{2}", imageId);
    }
    return retrieveCriteria;
  }

  public offerHotelReservation retrieve(String confirmationNumber,
                                      String confirmationDate) {
    offerHotelReservation offerHotelReservation = new offerHotelReservation();
    try {
      String pk = offerConstants.RES + confirmationNumber;
      offerHotelReservation = offerRetrieveDao.retrieve(pk, confirmationNumber, confirmationDate);
    } catch (Exception e) {
      LOGGER.error("Exception while fetching the reservation based on CF and CD {} ", ExceptionUtils.getStackTrace(e));
      return null;
    }
    return offerHotelReservation;
  }

  public offerReservationRetrieveResponse retrieveReservations(String confirmationNumber,
                                                             String confirmationDate,
                                                             String imageId, UserPermissionsResult userPermissionsResult) {
    offerReservationRetrieveResponse offerReservationRetrieveResponse = new offerReservationRetrieveResponse();
    String retrieveCriteria = getRetrieveCriteria(confirmationNumber, confirmationDate, imageId);
    LOGGER.info("Retrieve Criteria for the reservation is {} ", retrieveCriteria);
    offerReservationRetrieveResponse.setRetrieveCriteria(retrieveCriteria);
    offerReservationRetrieveResponse.setNumberImagesFound(0);
    List<offerHotelReservation> offerHotelReservationRetrieveList = null;
    List<Error> errors = new ArrayList<>();
    try {
      String pk = offerConstants.RES + confirmationNumber;
      LOGGER.info("Created pk {} ", pk);
      offerHotelReservationRetrieveList = offerRetrieveDao.retrieveReservations(pk,
          confirmationNumber,
          confirmationDate, imageId);
      if (offerHotelReservationRetrieveList != null) {
        LOGGER.debug("offerHotelReservationRetrieveList {} ", offerHotelReservationRetrieveList);
        if (offerHotelReservationRetrieveList.stream()
            .filter(c -> c.getRawData() != null && (c.getRawData().equals(offerConstants.KEY_NOT_FOUND)
                || c.getRawData().equals(offerConstants.ERROR_CONNECTION)))
            .findFirst()
            .isPresent()) {
          errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
          throw new ValidationException(errors);
        }
        offerReservationRetrieveResponse.setResults(offerHotelReservationRetrieveList);
        offerReservationRetrieveResponse.setNumberImagesFound(offerHotelReservationRetrieveList.size());
      }
    } catch (ValidationException e) {
      if (e.getErrorList() != null && e.getErrorList().size() == 0) {
        errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      }
      LOGGER.error("Exception while Retrieving the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(e.getErrorList());
    } catch (Exception e) {
      errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      LOGGER.error("Exception while Retrieving the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(errors);
    }
    //currency service
    currencyService.setUsdCurrency(offerReservationRetrieveResponse);
    //Mask for
    if (userPermissionsResult != null && userPermissionsResult.getUserPermission() != null
        && userPermissionsResult.getUserPermission().getPermission() != null) {
      Permission permission = userPermissionsResult.getUserPermission().getPermission();
      if (permission != null && Boolean.FALSE.equals(permission.isCanViewPII())) {
        maskingUtil.maskPIIDataBasedOnUserPermission(permission, offerReservationRetrieveResponse.getResults());
      }
    }
    return offerReservationRetrieveResponse;
  }

  public offerReservationResponse search(offerReservationRequest offerReservationRequest,
                                       UserPermissionsResult userPermissionsResult) {
    String searchCriteria = getSearchCriteria(offerReservationRequest);
    String transaction_Id = searchCriteria;
    MDC.put(transaction_Id, UUID.randomUUID().toString());
    LOGGER.debug("searchCriteria for the reservation is {} ", searchCriteria);
    offerReservationResponse offerResponse = new offerReservationResponse();
    offerResponse.setNumberResultsFound(0);
    offerResponse.setSearchCriteria(searchCriteria);
    List<offerHotelReservation> offerHotelReservationList = null;
    List<Error> errors = new ArrayList<>();
    try {
      ExecutionPlan executionPlan = QueryAnalyzer.getInstance().getExecutionPlan(offerReservationRequest);
      LOGGER.debug("Execution Plan {} ", executionPlan);
      if (executionPlan != null) {
        offerSearchDto dto = offerSearchUtil.getSearchTableMetaData(executionPlan, offerReservationRequest);
        LOGGER.debug("offerSearchDto details {} ", dto);
        if (dto != null) {
          offerHotelReservationList = offerSearchDao.search(dto, offerReservationRequest);
        } else {
          LOGGER.info("PK identified for search request is null {} ", searchCriteria);
          errors.add(new Error(offerConstants.LOW_CORDIALITY_ERROR_CODE, offerConstants.LOW_CORDIALITY_ERROR_MESSAGE));
          throw new ValidationException(errors);
        }
      } else {
        LOGGER.info("executionPlan returned search query is low cardinality {} ", searchCriteria);
        errors.add(new Error(offerConstants.LOW_CORDIALITY_ERROR_CODE, offerConstants.LOW_CORDIALITY_ERROR_MESSAGE));
        throw new ValidationException(errors);
      }
      if (offerHotelReservationList != null) {
        offerResponse.setResults(offerHotelReservationList);
        offerResponse.setNumberResultsFound(offerHotelReservationList.size());
      }
      validateResponse(offerResponse, errors, searchCriteria);
      if (userPermissionsResult != null && userPermissionsResult.getUserPermission() != null
          && userPermissionsResult.getUserPermission().getPermission() != null) {
        Permission permission = userPermissionsResult.getUserPermission().getPermission();
        if (permission != null && Boolean.FALSE.equals(permission.isCanViewPII()) && !isTableLOY2(executionPlan)) {
          maskingUtil.maskFieldsForSearchScreen(offerResponse.getResults(), userPermissionsResult);
        }
      }
    } catch (ValidationException e) {
      MDC.remove(transaction_Id);
      if (e.getErrorList() != null && e.getErrorList().size() == 0) {
        errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      }
      LOGGER.error("Exception  while searching the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(e.getErrorList());
    } catch (Exception e) {
      MDC.remove(transaction_Id);
      errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      LOGGER.error("Exception  while searching the reservations {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(errors);
    }
    MDC.remove(transaction_Id);
    return offerResponse;
  }

  private boolean isTableLOY2(ExecutionPlan executionPlan) {
    return Optional.ofNullable(executionPlan).map(ExecutionPlan::getSearchTable)
        .map(table -> offerConstants.PK_LOY2.equals(table.getTable()))
        .orElse(false);
  }

  private void validateResponse(offerReservationResponse offerResponse,
                                List<Error> errors,
                                String searchCriteria) {
    if (((null == offerResponse) || (null != offerResponse.getNumberResultsFound()
        && (offerResponse.getNumberResultsFound() > 900
        || offerResponse.getNumberResultsFound() == 0))) && CollectionUtils.isEmpty(errors)) {
      LOGGER.info("offer search result validation failed for search criteria {} ", searchCriteria);
      offerResponseValidator.validateSearchResponse(offerResponse);
    }
  }

  public ChangeLog compareReservations(String confirmationNumber, String confirmationDate, String imageId) {
    String currentImage = "";
    String previousImage = "";
    ChangeLog compare = null;
    SyncReservationsRequest currentImgV2 = null;
    SyncReservationsRequest previoiusImgV2 = null;
    SynchronizeReservation currentImgV3 = null;
    SynchronizeReservation previoiusImgV3 = null;
    String pk = offerConstants.RES + confirmationNumber;

    offerHotelReservation offerHotelReservation = new offerHotelReservation();
    offerHotelReservation.setConfirmationNumber(confirmationNumber);
    offerHotelReservation.setConfirmationDate(confirmationDate);
    offerHotelReservation.setImageId(imageId);

    boolean image1 = false;
    boolean image2 = false;

    try {
      image1 = checkExistinDynamo(pk, confirmationNumber, confirmationDate, imageId);
      image2 = checkExistinDynamo(pk, confirmationNumber, confirmationDate, String.valueOf(Integer.parseInt(imageId) - 1));
    } catch (Exception e) {
      List<Error> errors = new ArrayList<>();
      errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      LOGGER.error("Exception  while getting the image {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(errors);
    }

    if (StringUtils.isNotBlank(confirmationNumber.trim()) && StringUtils.isNotBlank(confirmationDate.trim())
        && StringUtils.isNotBlank(imageId.trim())) {
      currentImage = confirmationNumber.concat("_").concat(confirmationDate).concat("_").concat(imageId);
      previousImage = confirmationNumber.concat("_").concat(confirmationDate).concat("_")
          .concat(String.valueOf(Integer.parseInt(imageId) - 1));
    }

    imageComparisonResponseValidator.validate(image1, true, currentImage, previousImage, 0);

    List<Error> errors = new ArrayList<>();
    EdaMessage currImage = s3CommonUtil.getEDAMessage(offerHotelReservation);

    if (!image2) {
      Integer availableLastPrevImage = getAvailableLastImage(pk, confirmationNumber, confirmationDate,
          String.valueOf(Integer.parseInt(imageId) - 1));
      if (null == availableLastPrevImage) {
        imageComparisonResponseValidator.validate(image1, false, currentImage, previousImage, 0);
      }
      offerHotelReservation.setImageId(String.valueOf(availableLastPrevImage));
    } else {
      offerHotelReservation.setImageId(String.valueOf(Integer.parseInt(imageId) - 1));
    }
    EdaMessage prevImage = s3CommonUtil.getEDAMessage(offerHotelReservation);

    if (currImage == null || prevImage == null) {
      errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      throw new ValidationException(errors);
    }

    String currImageversion = computeReservationVersion(currImage);
    String prevImageversion = computeReservationVersion(prevImage);

    try {
      if ("V2".equals(currImageversion) && "V2".equals(prevImageversion)) {
        currentImgV2 = offerObjectMapper.readValue(currImage.getMessage(), SyncReservationsRequest.class);
        previoiusImgV2 = offerObjectMapper.readValue(prevImage.getMessage(), SyncReservationsRequest.class);
        compare = offerChangeLogDAO.compareV2Images(currentImgV2, previoiusImgV2, currImage.getMessage(),
            prevImage.getMessage());
      } else if ("V3".equals(currImageversion) && "V3".equals(prevImageversion)) {
        currentImgV3 = offerObjectMapper.readValue(currImage.getMessage(), SynchronizeReservation.class);
        previoiusImgV3 = offerObjectMapper.readValue(prevImage.getMessage(), SynchronizeReservation.class);
        compare = offerChangeLogDAO.compareV3Images(currentImgV3, previoiusImgV3, currImage.getMessage(),
            prevImage.getMessage());
      }
      LOGGER.info("Image Difference Log: {}", compare);
    } catch (ValidationException e) {

      if (e.getErrorList() != null && e.getErrorList().isEmpty()) {

        errors.add(new Error(offerConstants.EXCEPTION_OCCURS_ERROR_CODE, offerConstants.EXCEPTION_OCCURS_ERROR_MESSAGE));
      }
      LOGGER.error("Exception  while searching the images for compare APU {} ", ExceptionUtils.getStackTrace(e));
      throw new ValidationException(e.getErrorList());
    } catch (Exception e) {
      imageComparisonResponseValidator.validate(false, false, "", "", 1);
    }
    return compare;
  }

  public ResponseEntity<List<TapReservationResponse>> getTapReservations(String startDate, String endDate,
                                                                         String loyaltyId) {
    if (Objects.isNull(loyaltyId)) {
      return ResponseEntity.noContent().build();
    }
    startDate = offerValidator.adjustDateWithinRange(START_DATE, startDate);
    endDate = offerValidator.adjustDateWithinRange(END_DATE, endDate);
    endDate = offerValidator.adjustSameDate(startDate, endDate);
    var offerReservationRequest = new offerReservationRequest();
    offerReservationRequest.setCheckInDate(startDate);
    offerReservationRequest.setCheckOutDate(endDate);
    offerReservationRequest.setTapAgentId(loyaltyId);
    offerValidator.validateRequest(offerReservationRequest, List.of());
    var search = search(offerReservationRequest, null);
    var response = mapofferHotelReservationToTapReservationsResponse(search.getResults());
    return ResponseEntity.ok(response);
  }

  private List<TapReservationResponse> mapofferHotelReservationToTapReservationsResponse(List<offerHotelReservation> results) {
    if (CollectionUtils.isEmpty(results)) {
      return null;
    }
    return results.stream().map(res -> new TapReservationResponse(res.getConfirmationNumber(),
        res.getConfirmationDate(),
        new TapReservationResponse.Period(res.getCheckInDate(), res.getCheckOutDate()),
        new TapReservationResponse.GuestName(res.getGivenName(), res.getSurName()),
        res.getHotelMnemonic(), res.getRatePlanCode())).toList();
  }

  private boolean checkExistinDynamo(String pk, String confirmationNumber, String confirmationDate, String imageId) {
    List<Map<String, AttributeValue>> response = dynamoImageComparisonUtil.retrieveReservations(pk,
        confirmationNumber,
        confirmationDate, imageId);
    if (!CollectionUtils.isEmpty(response)) {
      return true;
    }
    return false;
  }

  private String computeReservationVersion(EdaMessage edaMessage) {
    try {
      if (edaMessage.getMetadata().getVersion().contains("3.0")) {
        return offerConstants.VERSION_V_3;
      } else {
        return offerConstants.VERSION_V_2;
      }
    } catch (Exception e) {
      return offerConstants.VERSION_UNKNOWN;
    }
  }

  private Integer getAvailableLastImage(String pk, String confirmationNumber, String confirmationDate, String imageId) {
    Integer nextLargeImage = null;
    try {
      List<Map<String, AttributeValue>> response = dynamoImageComparisonUtil.retrieveReservations(pk,
          confirmationNumber,
          confirmationDate, null);
      List<Integer> prevImagesList = new ArrayList<>();
      List<Integer> sortedList = new ArrayList<>();
      if (response == null) {
        return nextLargeImage;
      }
      for (Map<String, AttributeValue> map : response) {
        for (Map.Entry<String, AttributeValue> entrySet : map.entrySet()) {
          String key = (String) entrySet.getKey();
          String value = entrySet.getValue().getN();
          if (StringUtils.equalsIgnoreCase(key, offerConstants.IM)) {
            if (Integer.parseInt(value) < Integer.parseInt(imageId)) {

              prevImagesList.add(Integer.parseInt(value));
            }
          }
        }
      }
      if (!CollectionUtils.isEmpty(prevImagesList)) {
        sortedList = prevImagesList.stream().sorted().collect(Collectors.toList());
        nextLargeImage = sortedList.get(sortedList.size() - 1);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while identifying the next available image {} ", ExceptionUtils.getStackTrace(e));
      return nextLargeImage;
    }
    return nextLargeImage;
  }

  public EnrollmentResponse fetchPotentialEnrollments(String hotelMnemonic, String checkInDate) {
    offerValidator.validateRequestParams(checkInDate, hotelMnemonic);
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    LocalDate date = LocalDate.parse(checkInDate, formatter);

    EnrollmentResponse enrollmentResponse = new EnrollmentResponse();
    enrollmentResponse.setMonthToDate(getMonthToDateValue(date, hotelMnemonic, checkInDate));
    enrollmentResponse.setQuarterToDate(getQuarterToDateValue(date, hotelMnemonic, checkInDate));
    return enrollmentResponse;
  }

  private Integer getQuarterToDateValue(LocalDate date, String hotelMnemonic, String checkInDate) {
    String monthForQuarter = offerSearchUtil.getMonthForQuarter(date);
    String yearCheckin = offerSearchUtil.getYear(date);
    String startDate = yearCheckin + offerConstants.HYPHEN + monthForQuarter + offerConstants.HYPHEN + offerConstants.ONE;

    List<offerHotelReservation> offerHotelReservationRetrieveList = getReservations(hotelMnemonic, startDate, checkInDate);

    return offerHotelReservationRetrieveList.stream()
        .filter(offerHotelReservation -> offerHotelReservation.getLoyaltyId() == null)
        .toList().size();
  }

  private int getMonthToDateValue(LocalDate date, String hotelMnemonic, String checkInDate) {
    String monthCheckin = offerSearchUtil.getMonth(date);
    String yearCheckin = offerSearchUtil.getYear(date);
    String startDate = yearCheckin + offerConstants.HYPHEN + monthCheckin + offerConstants.HYPHEN + offerConstants.ONE;

    List<offerHotelReservation> offerHotelReservationRetrieveList = getReservations(hotelMnemonic, startDate, checkInDate);

    return offerHotelReservationRetrieveList.stream()
        .filter(offerHotelReservation -> offerHotelReservation.getLoyaltyId() == null)
        .toList().size();
  }

  private List<offerHotelReservation> getReservations(String hotelMnemonic, String startDate, String endDate) {
    return dynamoCommonUtil.removeDupliReservations(
        offerRetrieveDao.retrieveForPotentialEnrollments(offerConstants.HOTEL + hotelMnemonic, startDate, endDate)
            .stream()
            .sorted(Comparator.comparing(offerHotelReservation::getImageId).reversed())
            .toList());
  }
}
