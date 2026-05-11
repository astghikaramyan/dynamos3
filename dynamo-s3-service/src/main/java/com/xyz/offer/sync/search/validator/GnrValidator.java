package com.xyz.offer.sync.search.validator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.rolesAndPermission.common.Permission;
import com.xyz.offer.sync.rolesAndPermission.model.request.offerRolePermissionRequest;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;

@Component
public class offerValidator {

  public static final String CHECK_IN_DATE_RECEIVED_BEYOND_TWO_YEARS = "CheckInDate Received beyond two years {} ";
  public static final String DATE_VALIDATION_FAILED = "Date validation failed {} ";
  private static final String DATE_PATTERN = "yyyy-MM-dd";
  private static final String START_DATE = "startDate";
  private static final String END_DATE = "endDate";
  @Autowired
  private offerHeaderValidator offerHeaderValidator;

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerValidator.class);

  public List<Error> validate(offerReservationRequest reservationRequest, offerHeaders offerHeaders) {
    List<Error> errors = new ArrayList<>();
    errors = offerHeaderValidator.validate(offerHeaders);
    if (reservationRequest != null) {
      validateRequest(reservationRequest, errors);
    }
    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
    return errors;
  }

  public void validateRequest(offerReservationRequest offerReservationRequest, List<Error> errors) {
    String dateFormatPattern = "^(19|20)\\d\\d([- /.])(0[1-9]|1[012])\\2(0[1-9]|[12][0-9]|3[01])$";
    String checkInDate = offerReservationRequest.getCheckInDate();
    String checkOutDate = offerReservationRequest.getCheckOutDate();
    String loyaltyIdPattern = "^[0-9]{9}$";
    String hotelCodePattern = "^[a-zA-Z]{5}$";
    String linkId = offerReservationRequest.getLinkId();

    if (StringUtils.isNotBlank(linkId) && (StringUtils.isNotBlank(checkInDate)
        || StringUtils.isNotBlank(checkOutDate)
        || StringUtils.isNotBlank(offerReservationRequest.getCancellationNumber())
        || StringUtils.isNotBlank(offerReservationRequest.getConfirmationNumber())
        || StringUtils.isNotBlank(offerReservationRequest.getEmail())
        || StringUtils.isNotBlank(offerReservationRequest.getGivenName())
        || StringUtils.isNotBlank(offerReservationRequest.getHotelMnemonic())
        || StringUtils.isNotBlank(offerReservationRequest.getLast4CreditCardDigits())
        || StringUtils.isNotBlank(offerReservationRequest.getLoyaltyId())
        || StringUtils.isNotBlank(offerReservationRequest.getSurName())
        || StringUtils.isNotBlank(offerReservationRequest.getToken())
        || StringUtils.isNotBlank(offerReservationRequest.getThirdPartyConfirmationNumber())
        || StringUtils.isNotBlank(offerReservationRequest.getTravelAgentId()))) {

      LOGGER.info("LinkId validation failed {} ", linkId);
      prepareError(errors, offerConstants.LINK_ID_NOT_ALONE_ERROR_CODE,
          offerConstants.LINK_ID_NOT_ALONE_ERROR_MESSAGE);

    }
    //Scenario 1: Correct Date Format entered by user
    if (StringUtils.isNotBlank(checkInDate)) {
      if (!Pattern.compile(dateFormatPattern).matcher(checkInDate).find()) {
        LOGGER.info("CheckInDate validation failed {} ", checkInDate);
        prepareError(errors, offerConstants.DATE_FORMAT_ERROR_CODE,
            offerConstants.DATE_FORMAT_ERROR_MESSAGE.replace("{0}", "start"));
      }
    }
    if (StringUtils.isNotBlank(checkOutDate)) {
      if (!Pattern.compile(dateFormatPattern).matcher(checkOutDate).find()) {
        LOGGER.info("CheckOutDate validation failed {} ", checkOutDate);
        prepareError(errors, offerConstants.DATE_FORMAT_ERROR_CODE,
            offerConstants.DATE_FORMAT_ERROR_MESSAGE.replace("{0}", "end"));
      }
    }

    //Scenario 3: Start Date less than two year
    if (StringUtils.isNotBlank(checkInDate) && !validateStartDateinRange(checkInDate)) {
      LOGGER.info(CHECK_IN_DATE_RECEIVED_BEYOND_TWO_YEARS, checkInDate);
      prepareError(errors, offerConstants.CHECK_IN_DATE_LESS_THAN_TWO_YEARS_ERROR_CODE,
          offerConstants.CHECK_IN_DATE_LESS_THAN_TWO_YEARS_ERROR_MESSAGE);
    }
    //Scenario 4: Start Date less than End date
    if (StringUtils.isNotBlank(checkInDate) && StringUtils.isNotBlank(checkOutDate)
        && !StringUtils.equalsIgnoreCase(checkInDate, checkOutDate)
        && !validateStartAndEndDate(checkInDate,
        checkOutDate)) {
      LOGGER.info(CHECK_IN_DATE_RECEIVED_BEYOND_TWO_YEARS, checkInDate);

      prepareError(errors, offerConstants.CHECK_IN_DATE_LESS_THAN_CHECK_OUT_ERROR_CODE,
          offerConstants.CHECK_IN_DATE_LESS_THAN_CHECK_OUT_ERROR_MESSAGE);
    }
    //Scenario 5: Start Date equal to End date
    if (StringUtils.isNotBlank(checkInDate) && StringUtils.isNotBlank(checkOutDate)
        && validateStartAndEndDateEqual(checkInDate, checkOutDate)) {

      LOGGER.info(CHECK_IN_DATE_RECEIVED_BEYOND_TWO_YEARS, checkInDate);
      prepareError(errors, offerConstants.CHECK_IN_DATE_EQUAL_TO_CHECK_OUT_ERROR_CODE,
          offerConstants.CHECK_IN_DATE_EQUAL_TO_CHECK_OUT_ERROR_MESSAGE);
    }
    //scenario 6: Credit Card number must be numeric
    if (null != offerReservationRequest.getLast4CreditCardDigits()) {
      if (!offerReservationRequest.getLast4CreditCardDigits().equals("")
          && !offerReservationRequest.getLast4CreditCardDigits().matches("^\\d+$")) {
        LOGGER.info("Credit Card validation failed {} ", offerReservationRequest.getLast4CreditCardDigits());
        prepareError(errors, offerConstants.CREDIT_CARD_NUMBER_ONLY_ERROR_CODE,
            offerConstants.CREDIT_CARD_NUMBER_ONLY_ERROR_MESSAGE);
      }
    }

    //scenario 7: Loyalty number must be numeric
    if (null != offerReservationRequest.getLoyaltyId()) {
      if (!offerReservationRequest.getLoyaltyId().equals("") && !offerReservationRequest.getLoyaltyId().matches("^\\d+$")) {
        LOGGER.info("Loyalty Id validation failed {} ", offerReservationRequest.getLoyaltyId());

        prepareError(errors, offerConstants.LOYALTY_ID_NUMBER_ONLY_ERROR_CODE,
            offerConstants.LOYALTY_ID_NUMBER_ONLY_ERROR_MESSAGE);
        //scenario 8: Loyalty number must be 9 digits
      } else if (!offerReservationRequest.getLoyaltyId().equals("")
          && !Pattern.compile(loyaltyIdPattern).matcher(offerReservationRequest.getLoyaltyId()).find()) {
        LOGGER.info("Loyalty Id validation failed {} ", offerReservationRequest.getLoyaltyId());

        prepareError(errors, offerConstants.LOYALTY_NINE_DIGITS_ONLY_ERROR_CODE,
            offerConstants.LOYALTY_NINE_DIGITS_ONLY_ERROR_MESSAGE);
      }
    }
    //scenario 8: Hotel Code must be 5 characters
    if (null != (offerReservationRequest.getHotelMnemonic())) {
      if (!offerReservationRequest.getHotelMnemonic().equals("")
          && !Pattern.compile(hotelCodePattern).matcher(offerReservationRequest.getHotelMnemonic()).find()) {
        LOGGER.info("Hotel Code validation failed {} ", offerReservationRequest.getHotelMnemonic());
        prepareError(errors, offerConstants.HOTEL_CODE_FIVE_CHARACTERS_ONLY_ERROR_CODE,
            offerConstants.HOTEL_CODE_FIVE_CHARACTERS_ONLY_ERROR_MESSAGE);
      }
    }
    //scenario 9: Travel Agent must be numeric
    if (null != offerReservationRequest.getTravelAgentId()) {
      if (!offerReservationRequest.getTravelAgentId().equals("")
          && !offerReservationRequest.getTravelAgentId().matches("^\\d+$")) {
        LOGGER.info("Travel Agent validation failed {} ", offerReservationRequest.getTravelAgentId());
        prepareError(errors, offerConstants.TRAVEL_AGENT_NUMBER_ONLY_ERROR_CODE,
            offerConstants.TRAVEL_AGENT_NUMBER_ONLY_ERROR_MESSAGE);
      }
    }
    //scenario 10: Both Confirmation and Cancellation number received
    if (null != offerReservationRequest.getConfirmationNumber() && null != offerReservationRequest.getCancellationNumber()) {
      if (!offerReservationRequest.getConfirmationNumber().equals("")
          && offerReservationRequest.getConfirmationNumber().matches("^\\d+$")
          && !offerReservationRequest.getCancellationNumber().equals("")
          && offerReservationRequest.getCancellationNumber().matches("^\\d+$")) {
        LOGGER.info("Confirmation Number validation failed {} ", offerReservationRequest.getCancellationNumber());
        prepareError(errors, offerConstants.BOTH_CAN_AND_CON_ERROR_CODE, offerConstants.BOTH_CAN_AND_CON_ERROR_MESSAGE);
      }
    }
    //scenario 11: Confirmation number must be numeric
    if (null != offerReservationRequest.getConfirmationNumber()) {
      if (!offerReservationRequest.getConfirmationNumber().equals("")
          && !offerReservationRequest.getConfirmationNumber().matches("^\\d+$")) {
        LOGGER.info("Confirmation Number validation failed {} ", offerReservationRequest.getConfirmationNumber());
        prepareError(errors, offerConstants.CONFIRMATION_NUMBER_ONLY_ERROR_CODE,
            offerConstants.CONFIRMATION_NUMBER_ONLY_ERROR_MESSAGE);
      }
    }
    //scenario 12: Cancellation number must be numeric
    if (null != offerReservationRequest.getCancellationNumber()) {
      if (!offerReservationRequest.getCancellationNumber().equals("")
          && !offerReservationRequest.getCancellationNumber().matches("^\\d+$")) {
        LOGGER.info("Confirmation Number validation failed {} ", offerReservationRequest.getCancellationNumber());
        prepareError(errors, offerConstants.CANCELLATION_NUMBER_ONLY_ERROR_CODE,
            offerConstants.CANCELLATION_NUMBER_ONLY_ERROR_MESSAGE);
      }
    }
    if (validateSearchCriteria(offerReservationRequest)) {
      LOGGER.info("Search criteria for reservation request validation failed {} ", offerReservationRequest);
      StringBuilder error = new StringBuilder();
      error.append(offerConstants.SEARCH_CRITERIA_ERROR_MESSAGE);
      error.append(offerConstants.SEARCH_CRITERIA_ERROR_MESSAGE_1);
      error.append(offerConstants.SEARCH_CRITERIA_ERROR_MESSAGE_2);
      prepareError(errors, offerConstants.SEARCH_CRITERIA_ERROR_CODE, error.toString()
      );
    }

    //Scenario 13:  Must have Last Name
    if (offerReservationRequest.getGivenName() != null
        && !offerReservationRequest.getGivenName().trim().isEmpty()
        && StringUtils.isNotBlank(offerReservationRequest.getGivenName())
        && StringUtils.isBlank(offerReservationRequest.getSurName())) {
      LOGGER.info("FirstName&LastName for reservation request validation failed {} ", offerReservationRequest);
      prepareError(errors, offerConstants.FIRST_NAME_WITH_OUT_LAST_NAME_ERROR_CODE,
          offerConstants.FIRST_NAME_WITH_OUT_LAST_NAME_ERROR_MESSAGE);
    }

    //Scenario 14:  Must have Last Name
    if (offerReservationRequest.getSurName() != null
        && !offerReservationRequest.getSurName().trim().isEmpty()
        && (StringUtils.contains(offerReservationRequest.getSurName().trim(), "%")
        && offerReservationRequest.getSurName().trim().length() == 1)) {
      LOGGER.info("LastName for reservation request with '%' received with validation failed {} ",
          offerReservationRequest);
      prepareError(errors, offerConstants.LAST_NAME_MINIMUM_CHARACTERS_ERROR_CODE,
          offerConstants.LAST_NAME_MINIMUM_CHARACTERS_ERROR_MESSAGE);
    }

  }

  private boolean validateSearchCriteria(offerReservationRequest offerReservationRequest) {
    return StringUtils.isBlank(offerReservationRequest.getCheckInDate())
        && StringUtils.isBlank(offerReservationRequest.getCheckOutDate())
        && StringUtils.isBlank(offerReservationRequest.getCancellationNumber())
        && StringUtils.isBlank(offerReservationRequest.getConfirmationNumber())
        && StringUtils.isBlank(offerReservationRequest.getEmail())
        && StringUtils.isBlank(offerReservationRequest.getGivenName())
        && StringUtils.isBlank(offerReservationRequest.getHotelMnemonic())
        && StringUtils.isBlank(offerReservationRequest.getLast4CreditCardDigits())
        && StringUtils.isBlank(offerReservationRequest.getLoyaltyId())
        && StringUtils.isBlank(offerReservationRequest.getSurName())
        && StringUtils.isBlank(offerReservationRequest.getToken())
        && StringUtils.isBlank(offerReservationRequest.getThirdPartyConfirmationNumber())
        && StringUtils.isBlank(offerReservationRequest.getTravelAgentId())
        && StringUtils.isBlank(offerReservationRequest.getLinkId())
        && StringUtils.isBlank(offerReservationRequest.getPhone())
        && StringUtils.isBlank(offerReservationRequest.getTapAgentId());
  }

  private boolean validateStartAndEndDateEqual(String checkInDate, String checkOutDate) {
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      LocalDate startDate = LocalDate.parse(checkInDate, formatter);
      LocalDate endDate = LocalDate.parse(checkOutDate, formatter);
      return startDate.isEqual(endDate);
    } catch (Exception e) {
      LOGGER.error("Exception while parsing the dateFormat {} ", checkInDate);
      LOGGER.error("Exception while parsing the dateFormat {} ", ExceptionUtils.getStackTrace(e));
    }
    return false;
  }

  private boolean validateStartAndEndDate(String checkInDate, String checkOutDate) {
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      LocalDate startDate = LocalDate.parse(checkInDate, formatter);
      LocalDate endDate = LocalDate.parse(checkOutDate, formatter);
      return startDate.isBefore(endDate);
    } catch (Exception e) {
      LOGGER.error("Exception while parsing the dateFormat {} ", checkInDate);
      LOGGER.error("Exception while parsing the dateFormat {} ", ExceptionUtils.getStackTrace(e));
    }
    return true;
  }

  private boolean validateStartDateinRange(String checkInDate) {
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      LocalDate startDate = LocalDate.parse(checkInDate, formatter);
      LocalDate currentDateMinus2Years = LocalDate.now().minusYears(2);
      return currentDateMinus2Years.isBefore(startDate);
    } catch (Exception e) {
      LOGGER.error("Exception while parsing the dateFormat {} ", checkInDate);
      LOGGER.error("Exception while parsing the dateFormat {} ", ExceptionUtils.getStackTrace(e));
    }
    return true;
  }

  private void prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
  }

  public void validateRequestParams(String checkInDate, String hotelMnemonic) {
    List<Error> errors = new ArrayList<>();

    if (StringUtils.isBlank(hotelMnemonic) || StringUtils.isEmpty(hotelMnemonic)
        || StringUtils.EMPTY.equals(hotelMnemonic)) {
      LOGGER.info("Missing hotel code.");
      prepareError(errors, offerConstants.HOTEL_CODE_NOT_SET_ERROR_CODE,
          offerConstants.HOTEL_CODE_NOT_SET_ERROR_MESSAGE);
    }
    if (StringUtils.isNotBlank(checkInDate)) {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      LocalDate startDate = null;
      try {
        startDate = LocalDate.parse(checkInDate, formatter);
      } catch (Exception e) {
        LOGGER.info(DATE_VALIDATION_FAILED, checkInDate);
        Error error = new Error();
        error.setCode(offerConstants.DATE_FORMAT_ERROR_CODE);
        error.setMessage(offerConstants.DATE_FORMAT_ERROR_MESSAGE.replace("{0}", "Given"));
        errors.add(error);
        throw new ValidationException(errors);
      }
      if (!(startDate != null
          && ((startDate.isBefore(LocalDate.now().plusDays(1)))
          || (startDate.isEqual(LocalDate.now().plusDays(1)))))) {

        LOGGER.info(DATE_VALIDATION_FAILED, checkInDate);
        prepareError(errors, offerConstants.DATE_ERROR_CODE,
            offerConstants.DATE_ERROR_MESSAGE);
      }

      LocalDate today = LocalDate.now();

      int month = today.getMonthValue();
      int quarterToday = ((month - 1) / 3) + 1;
      int year = today.getYear();
      int monthCheckin = Optional.ofNullable(startDate)
          .map(LocalDate::getMonthValue)
          .orElse(0);
      int quarterCheckin = ((monthCheckin - 1) / 3) + 1;

      int yearCheckin = Optional.ofNullable(startDate)
          .map(LocalDate::getYear)
          .orElse(0);

      if (startDate != null && startDate.isAfter(today) && quarterToday != quarterCheckin) {
        LOGGER.debug("Incoming date is beyond server date {} ", checkInDate);
        today = today.plusDays(1);
        month = today.getMonthValue();
        quarterToday = ((month - 1) / 3) + 1;
        year = today.getYear();
      }

      if (!((year + quarterToday) == (yearCheckin + quarterCheckin))) {

        LOGGER.info(DATE_VALIDATION_FAILED, checkInDate);
        prepareError(errors, offerConstants.QUATER_ERROR_CODE,
            offerConstants.QUATER_ERROR_MESSAGE);
      }
    } else {
      LOGGER.info(DATE_VALIDATION_FAILED, checkInDate);
      prepareError(errors, offerConstants.DATE_NOT_SET_ERROR_CODE,
          offerConstants.DATE_NOT_SET_ERROR_MESSAGE);
    }

    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
  }

  public List<Error> validate(offerRolePermissionRequest offerRolePermissionRequest, offerHeaders offerHeaders) {
    List<Error> errors;
    errors = offerHeaderValidator.validate(offerHeaders);
    if (offerRolePermissionRequest != null) {
      validateRequest(offerRolePermissionRequest, errors);
    }
    if (!errors.isEmpty()) {
      throw new ValidationException(errors);
    }
    return errors;
  }

  private void validateRequest(offerRolePermissionRequest offerRolePermissionRequest, List<Error> errors) {
    String role = offerRolePermissionRequest.getRole();

    if (role == null || !(role instanceof String)) {
      prepareError(errors, offerConstants.INVALID_ROLE_ERROR_CODE, offerConstants.INVALID_ROLE_ERROR_MESSAGE);
      return;
    }

    Permission permission = offerRolePermissionRequest.getPermission();
    if (permission == null) {
      prepareError(errors, offerConstants.INVALID_ROLE_ERROR_CODE, offerConstants.INVALID_ROLE_ERROR_MESSAGE);
    }
  }

  public String adjustDateWithinRange(String dateName, String date) {
    var now = LocalDate.now();
    var nowPlus2Years = now.plusYears(2);
    var nowMinus1Year = now.minusYears(1);
    if (org.apache.commons.lang3.StringUtils.isBlank(date)) {
      return getDefaultDate(dateName, nowMinus1Year, nowPlus2Years, now);
    }
    var inputDate = LocalDate.parse(date, DateTimeFormatter.ofPattern(DATE_PATTERN));
    switch (dateName) {
      case START_DATE:
        return isDateInRange(inputDate, nowPlus2Years, nowMinus1Year) ? nowMinus1Year.toString() : date;
      case END_DATE:
        return isDateInRange(inputDate, nowPlus2Years, nowMinus1Year) ? nowPlus2Years.toString() : date;
      default:
        return date;
    }
  }

  private String getDefaultDate(String dateName, LocalDate lowerLimit, LocalDate upperLimit, LocalDate now) {
    switch (dateName) {
      case START_DATE:
        return lowerLimit.toString();
      case END_DATE:
        return upperLimit.toString();
      default:
        return now.toString();
    }
  }

  private boolean isDateInRange(LocalDate inputDate, LocalDate future, LocalDate past) {
    return inputDate.isAfter(future) || inputDate.isBefore(past);
  }

  /**
   * Adjusts the end date to ensure it is not the same as the start date.
   * If the start date and end date are the same, the end date is incremented by one day.
   * This is required to avoid scenarios where the start and end dates are identical,
   * which may cause issues in date range validations or processing.
   *
   * @param startDate the start date in 'yyyy-MM-dd' format
   * @param endDate the end date in 'yyyy-MM-dd' format
   * @return the adjusted end date if necessary, otherwise the original end date
   */
  public String adjustSameDate(String startDate, String endDate) {
    if (Objects.isNull(startDate) || Objects.isNull(endDate)) {
      return LocalDate.now().plusYears(2).toString();
    }
    return Objects.equals(startDate, endDate)
        ? LocalDate.parse(startDate, DateTimeFormatter.ofPattern(DATE_PATTERN)).plusDays(1).toString()
        : endDate;
  }
}