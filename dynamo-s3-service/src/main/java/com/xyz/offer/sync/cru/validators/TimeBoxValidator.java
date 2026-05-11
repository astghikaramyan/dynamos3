package com.xyz.offer.sync.cru.validators;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.cru.common.v3.HcsResponse;
import com.xyz.offer.sync.cru.common.v3.HotelInfo;
import com.xyz.offer.sync.cru.common.v3.Policies;
import com.xyz.offer.sync.cru.common.v3.Profile;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;

@Component
public class TimeBoxValidator {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(TimeBoxValidator.class);
  /**
   * Time boxing of when email can be sent out: lower bound for existing
   * check-in time scenario.
   */
  protected static final int TIMEBOXING_CHECKIN_LOWER_BOUND_HRS = 5;

  /**
   * Time boxing of when email can be sent out: upper bound for existing
   * check-in time scenario.
   */
  protected static final int TIMEBOXING_CHECKIN_UPPER_BOUND_HRS = 48;

  /**
   * Time boxing of when email can be sent out: lower bound for missing
   * check-in time scenario.
   */
  protected static final int TIMEBOXING_DEFAULT_LOWER_BOUND_HRS = 24;

  /**
   * Time boxing of when email can be sent out: upper bound for missing
   * check-in time scenario.
   */
  protected static final int TIMEBOXING_DEFAULT_UPPER_BOUND_HRS = 72;
  public static final String USING_DEFAULT_VALUE = "Hotel check-in time is null or empty, using default value.";

  public List<Error> validateTimeboxing(final HcsResponse hcsResponse, offerHotelReservation offerHotelReservation) {
    String hcsHotelTimeZone = null;
    String hcsHtlCheckinTime = offerConstants.DEFAULT_CHECKIN_TIME_15_00_00;
    String hcsHtlCheckoutTime = offerConstants.DEFAULT_CHECKOUT_TIME_11_00_00;
    // Default values for hotel check-in time (3 PM) and time zone (UTC)
    int hotelCheckInHours = 15;
    int hotelCheckInMinutes = 0;
    ZoneId hotelTimeZone = ZoneOffset.UTC;
    // Default values for time boxing lower and upper bounds
    int lowerBound = TIMEBOXING_DEFAULT_LOWER_BOUND_HRS;
    int upperBound = TIMEBOXING_DEFAULT_UPPER_BOUND_HRS;

    if (hcsResponse != null) {
      Optional<List<HotelInfo>> htlContent = Optional.ofNullable(hcsResponse)
          .map(HcsResponse::getHotelInfo);

      if (htlContent.isPresent()) {
        List<HotelInfo> hotelInfos = htlContent.get();
        if (!hotelInfos.isEmpty()) {
          HotelInfo hotelInfo = hotelInfos.get(0);
          if (hotelInfo.getPolicies() != null) {
            hcsHotelTimeZone = Optional.ofNullable(hotelInfo.getProfile())
                .map(Profile::getTimeZone)
                .orElseGet(() -> Optional.ofNullable(hotelInfo.getProfile())
                    .map(Profile::getHotelTimeZone)
                    .orElse(null));

            hcsHtlCheckinTime = Optional.ofNullable(hotelInfo.getPolicies())
                .map(Policies::getCheckinTime)
                .orElse(offerConstants.DEFAULT_CHECKIN_TIME_15_00_00);
          }
        }
      }
    }

    String[] hotelCheckInTime = hcsHtlCheckinTime.split(":");
    if (hotelCheckInTime != null) {
      if (hotelCheckInTime.length > 0) {
        try {
          hotelCheckInHours = Integer.parseInt(hotelCheckInTime[0]);
          hotelCheckInMinutes = Integer.parseInt(hotelCheckInTime[1]);
        } catch (NumberFormatException e) {
          LOGGER.warn("Invalid check-in time format: {}", hotelCheckInTime[0], e);
          hotelCheckInHours = 15; // default value
        }
      } else {
        LOGGER.warn(USING_DEFAULT_VALUE);
        hotelCheckInHours = 15; // default value
      }

      if (hcsHotelTimeZone != null && !hcsHotelTimeZone.isEmpty()) {
        try {
          hotelTimeZone = ZoneId.of(hcsHotelTimeZone);
        } catch (DateTimeException e) {
          LOGGER.warn("Invalid time zone format: {}", hcsHotelTimeZone, e);
          hotelTimeZone = ZoneOffset.UTC; // fallback to default value
        }
      }

      LOGGER.info("Hotel local check-in time from HCS: checkInTime = '{}:{}', timeZone = '{}'",
          hotelCheckInHours, hotelCheckInMinutes, hotelTimeZone);

      lowerBound = TIMEBOXING_CHECKIN_LOWER_BOUND_HRS;
      upperBound = TIMEBOXING_CHECKIN_UPPER_BOUND_HRS;
    } else {
      LOGGER.debug("Hotel check-in time from HCS is empty!");
    }

    LOGGER.info(

            "Validating email time boxing using '{}-{}' "
                + "hrs window before hotel check-in time: time (24-hours format) = '{}:{}', timezone = '{}'",
            new Object[]{lowerBound, upperBound, hotelCheckInHours, hotelCheckInMinutes,
                hotelTimeZone.getId()});

    //Reservation is active
    checkReservationActive(offerHotelReservation, hcsHtlCheckoutTime, hotelTimeZone);

    if (offerHotelReservation != null && offerHotelReservation.getCheckInDate() != null) {
      Calendar checkInDate = convertStringToCalendar(offerHotelReservation.getCheckInDate());
      try {
        validateCheckInBounds(hotelCheckInHours, hotelCheckInMinutes, hotelTimeZone, lowerBound, upperBound, checkInDate);
      } catch (ValidationException e) {
        LOGGER.error("Exception while Retrieving the reservations {} ", ExceptionUtils.getStackTrace(e));
        throw new ValidationException(e.getErrorList());
      }
    } else {
      LOGGER.warn("Failed to retrieve check-in date from an active stay, so skipping time boxing validation!");
    }
    return null;
  }

  private void checkReservationActive(offerHotelReservation offerHotelReservation, String hcsHtlCheckoutTime,
                                      ZoneId hotelTimeZone) {
    List<Error> errors = new ArrayList<>();
    int hotelCheckoutHours = 11;
    int hotelCheckoutMinutes = 0;
    String[] hotelCheckoutTime = hcsHtlCheckoutTime.split(":");

    if (hcsHtlCheckoutTime != null) {
      if (hotelCheckoutTime.length > 0) {
        try {
          hotelCheckoutHours = Integer.parseInt(hotelCheckoutTime[0]);
          hotelCheckoutMinutes = Integer.parseInt(hotelCheckoutTime[1]);
        } catch (NumberFormatException e) {
          LOGGER.warn("Invalid check-in time format: {}", hotelCheckoutTime[0], e);
          hotelCheckoutHours = 11; // default value
        }
      } else {
        LOGGER.warn(USING_DEFAULT_VALUE);
        hotelCheckoutHours = 11; // default value
      }
      // Get the current date and time in a specific time zone
      final ZonedDateTime currentHotelTime = ZonedDateTime.now(hotelTimeZone);
      // Convert String date to LocalDate
      String checkOutDateDate = offerHotelReservation.getCheckOutDate();
      LocalDate localDate = LocalDate.parse(checkOutDateDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

      ZonedDateTime hotelCheckoutDateTime = ZonedDateTime.of(localDate,
          LocalTime.of(hotelCheckoutHours, hotelCheckoutMinutes), hotelTimeZone);
      //If reservation checkout Date time is before hotels current time
      if (hotelCheckoutDateTime.isBefore(currentHotelTime)) {
        prepareError(errors, offerConstants.MSG_NOT_ACTIVE_RESERVATION_ERROR_CODE,
            offerConstants.MSG_NOT_ACTIVE_RESERVATION_ERROR_MESSAGE);
        throw new ValidationException(errors);
      }
    }
  }

  private void validateCheckInBounds(final int hotelCheckInHours, final int hotelCheckInMinutes,
                                     final ZoneId hotelTimeZone, final int lowerBound,
                                     final int upperBound, final Calendar checkInDate) {
    // LocalDateTime object representing the check-in date and time in the hotel's time zone.
    final LocalDateTime checkInDateTime = LocalDateTime.of(checkInDate.get(Calendar.YEAR), checkInDate
            .get(Calendar.MONTH) + 1, checkInDate.get(Calendar.DAY_OF_MONTH), hotelCheckInHours,
        hotelCheckInMinutes);

    //Retrieves the current time in the hotel's time zone
    final ZonedDateTime currentHotelTime = ZonedDateTime.now(hotelTimeZone);
    final ZonedDateTime reservationCheckInDateTime = ZonedDateTime.of(checkInDateTime, hotelTimeZone);

    LOGGER.info("Current hotel time: '{}'", currentHotelTime);
    LOGGER.info("Reservation check-in time: '{}'", reservationCheckInDateTime);

    //calculates the difference in hours between the current hotel time
    // and the reservation's check-in time using ChronoUnit.HOURS.between.
    final long hoursBeforeCheckIn = ChronoUnit.HOURS.between(currentHotelTime, reservationCheckInDateTime);
    //If the hours are less than the lower bound,
    // it logs a debug message and throws a RoomUpgradeException for failing the lower bound validation.
    if (hoursBeforeCheckIn < lowerBound) {
      LOGGER.info("Failed lower bound validation for hours before check-in time: bound = '{}', actual = '{}'",
          lowerBound, hoursBeforeCheckIn);
      List<Error> errors = new ArrayList<>();
      prepareError(errors, offerConstants.MSG_TIMEBOXING_LOWER_BOUND_ERROR_CODE, offerConstants.MSG_TIMEBOXING_LOWER_BOUND);
      throw new ValidationException(errors);
    } else if (hoursBeforeCheckIn > upperBound) {
      //If the hours are more than the upper bound,
      //it logs a debug message and throws a RoomUpgradeException for failing the upper bound validation.
      LOGGER.info("Failed upper bound validation for hours before check-in time: bound = '{}', actual = '{}'",
          upperBound, hoursBeforeCheckIn);
      //Always use existing check-in upper bound in the error message to keep the message consistent.
      List<Error> errors = new ArrayList<>();
      prepareError(errors, offerConstants.MSG_TIMEBOXING_UPPER_BOUND_ERROR_CODE,
          String.format(offerConstants.MSG_TIMEBOXING_UPPER_BOUND, offerConstants.TIMEBOXING_CHECKIN_UPPER_BOUND_HRS));
      throw new ValidationException(errors);
    }
  }

  private List<Error> prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
    return errors;
  }

  public static Calendar convertStringToCalendar(String dateString) {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    Calendar calendar = Calendar.getInstance();
    try {
      Date date = sdf.parse(dateString);
      calendar.setTime(date);
    } catch (ParseException e) {
      LOGGER.warn("Failed to parse date string: {}", dateString, e);
    }
    return calendar;
  }
}