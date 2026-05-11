package com.xyz.offer.sync.cru.service;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.enterprise.reservation.model.v3.ahp.common.AhpStatus;
import com.xyz.offer.sync.cru.common.QueryParams;
import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.cru.common.v3.HcsResponse;
import com.xyz.offer.sync.cru.dao.HCMDao;
import com.xyz.offer.sync.cru.dao.MemberProfileDao;
import com.xyz.offer.sync.cru.model.response.CustomerRoomUpgradeResponse;
import com.xyz.offer.sync.cru.model.response.LookupCRUResultStayDates;
import com.xyz.offer.sync.cru.model.response.MemberProfileSummary;
import com.xyz.offer.sync.cru.model.response.RoomUpgradeEmailSuccessResponse;
import com.xyz.offer.sync.cru.validators.TimeBoxValidator;
import com.xyz.offer.sync.rolesAndPermission.dao.CommEsbDao;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;
import com.xyz.offer.sync.search.service.offerService;

@Component
public class CustomerRoomUpgradeService {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(CustomerRoomUpgradeService.class);

  private static final String KEY_VALUE_SEPARATOR = " ";
  private String sampleEmailMessage;

  @Autowired
  private offerService offerService;
  @Autowired
  private MemberProfileDao memberProfileDao;

  @Autowired
  private CommEsbDao commEsbDao;
  @Autowired
  private HCMDao hcmDao;
  @Autowired
  private TimeBoxValidator timeBoxValidator;
  @Autowired
  private ObjectMapper offerObjectMapper;

  @Autowired
  public CustomerRoomUpgradeService(offerService offerService,
      @Value("${sample.email.message}") String sampleEmailMessage,
      MemberProfileDao memberProfileDao,
      HCMDao hcmDao, TimeBoxValidator timeBoxValidator,CommEsbDao commEsbDao) {
    this.offerService = offerService;
    this.sampleEmailMessage = sampleEmailMessage;
    this.memberProfileDao = memberProfileDao;
    this.hcmDao = hcmDao;
    this.timeBoxValidator = timeBoxValidator;
    this.commEsbDao = commEsbDao;
  }

  public CustomerRoomUpgradeResponse loadContact(RequestMetadata metadata)
      throws ValidationException {
    CustomerRoomUpgradeResponse response = new CustomerRoomUpgradeResponse();
    MemberProfileSummary memberProfileSummary;
    List<Error> errors = new ArrayList<>();
    QueryParams queryParams = metadata.getQueryParams();
    offerReservationRetrieveResponse offerReservationRetrieveResponse;
    if (queryParams != null) {
      String membershipNumber = queryParams.getMembershipNumber();
      if (membershipNumber != null && !membershipNumber.matches("^\\d+$")) {
        errors.add(new Error(offerConstants.MEMBER_PROFILE_ERROR_CODE, offerConstants.MEMBER_PROFILE_ERROR_MESSAGE));

        throw new ValidationException(errors);
      }
      if (queryParams.getConfirmationNumber() == null || queryParams.getConfirmationNumber().isEmpty()
          || queryParams.getConfirmationNumber().length() < 6
          || queryParams.getConfirmationNumber().length() > 10
          || !StringUtils.isNumeric(queryParams.getConfirmationNumber())) {
        prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE);
        throw new ValidationException(errors);
      }
      checkQueryParam(queryParams, errors);
      String conf_date = queryParams.getConfirmationDate() == null ? StringUtils.EMPTY : queryParams.getConfirmationDate();

      LOGGER.info("Calling offer Retrieve reservation for conf number {}", queryParams.getConfirmationNumber());

      offerReservationRetrieveResponse = offerService.retrieveReservations(queryParams.getConfirmationNumber(),
          conf_date, StringUtils.EMPTY, null);
      if (offerReservationRetrieveResponse != null
          && (offerReservationRetrieveResponse.getResults() == null
          || offerReservationRetrieveResponse.getResults().isEmpty())) {
        prepareError(errors, offerConstants.MSG_CONF_NUMBER_NOT_FOUND_ERROR_CODE,
            offerConstants.MSG_CONF_NUMBER_NOT_FOUND_ERROR_MESSAGE);
        throw new ValidationException(errors);
      }
      LOGGER.info("offer Retrieved reservation Response {}", offerReservationRetrieveResponse);
      if (offerReservationRetrieveResponse != null && offerReservationRetrieveResponse.getResults() != null) {
        offerHotelReservation offerHotelReservation = offerReservationRetrieveResponse.getResults()
            .stream()
            .findFirst()
            .orElse(null);

        //Check segments
        checkSegments(offerHotelReservation, errors);

        if (offerHotelReservation != null && offerHotelReservation.getRawData() != null) {
          try {
            if (isSegmentStatusIsCancelled(offerHotelReservation.getRawData())) {
              LOGGER.info("Reservation is cancelled, no active segments");
              prepareError(errors, offerConstants.MSG_NO_ACTIVE_SEGMENTS_ERROR_CODE,
                  offerConstants.MSG_NO_ACTIVE_SEGMENTS_ERROR_MESSAGE);
              throw new ValidationException(errors);
            }
          } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
          }
        }
        offerHeaders offerHeaders = metadata.getofferHeaders();
        HcsResponse hcsResponse = hcmDao.getHotelContent(offerHotelReservation, offerHeaders);
        if (hcsResponse != null) {
          LOGGER.info("HCS Response: {}", hcsResponse);
          timeBoxValidator.validateTimeboxing(hcsResponse, offerHotelReservation);
        } else {
          LOGGER.info("HCS Response is null");
          prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE);
          throw new ValidationException(errors);
        }

        response.setConfirmationNumber(offerHotelReservation.getConfirmationNumber());
        response.confirmationDate(offerHotelReservation.getConfirmationDate());
        response.setMemberNumber(offerHotelReservation.getLoyaltyId());
        if (offerHotelReservation.getGivenName() == null) {
          prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE);
          throw new ValidationException(errors);
        }
        if (offerHotelReservation.getGivenName() != null && offerHotelReservation.getSurName() != null) {
          response.setGuestName(StringUtils.join(offerHotelReservation.getGivenName(), KEY_VALUE_SEPARATOR,
              offerHotelReservation.getSurName()));
        } else {
          response.setGuestName(offerHotelReservation.getGivenName());
        }
        response.setGuestEmail(offerHotelReservation.getEmail());
        String hotelCode;
        if (!StringUtils.isEmpty(offerHotelReservation.getHotelMnemonic())) {
          hotelCode = offerHotelReservation.getHotelMnemonic();
          response.setHotel(hotelCode.toUpperCase());
        } else {
          hotelCode = queryParams.getHotelMnemonic();
          response.setHotel(hotelCode.toUpperCase());
        }

        LookupCRUResultStayDates stayDates = new LookupCRUResultStayDates();
        stayDates.setStart(offerHotelReservation.getCheckInDate());
        stayDates.setEnd(offerHotelReservation.getCheckOutDate());
        response.setStayDates(stayDates);
        response.setSampleEmailMessage(sampleEmailMessage);
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
        RoomUpgradeEmailSuccessResponse emailStatusResponse = commEsbDao.fetchRoomUpgradeEmailStatus(metadata,hotelCode,
            offerHotelReservation.getConfirmationNumber(), 	conf_date);
        if (emailStatusResponse != null && emailStatusResponse.getEmailSent()) {
          LOGGER.info("Already Email sent to Member. Unable to process Request {}",emailStatusResponse);
          StringBuilder responseStrBuilder = new StringBuilder();
          responseStrBuilder.append(response.getGuestName())
                    .append(offerConstants.COMM_ESB_EMAIL_STATUS_FAILURE_ERROR_MESSAGE)
                    .append(parseConfimrationDate(emailStatusResponse.getEmailSentDate()));
          prepareError(errors, offerConstants.COMM_ESB_EMAIL_STATUS_FAILURE_ERROR_CODE,responseStrBuilder.toString());
          throw new ValidationException(errors);
        }
        if (membershipNumber == null || membershipNumber.isEmpty()) {
          String loyaltyIDFromoffer = offerHotelReservation.getLoyaltyId();
          LOGGER.info("Request does not have membership number,fetching member profile for loyalty number from DynamoDB {}",
              loyaltyIDFromoffer);
          if (loyaltyIDFromoffer != null) {
            memberProfileSummary = memberProfileDao.retrieveMemberProfile(loyaltyIDFromoffer,
                metadata);
            response.setMemberNumber(offerHotelReservation.getLoyaltyId());
          } else {
            LOGGER.error("Membership Number not available in both request and DB. Unable to process Request ");
            prepareError(errors, offerConstants.MEMBER_PROFILE_ERROR_CODE, offerConstants.MEMBER_PROFILE_ERROR_MESSAGE);
            throw new ValidationException(errors);
          }
        } else if (!(queryParams.getMembershipNumber().equals(offerHotelReservation.getLoyaltyId()))) {
          LOGGER.error("Mismatch of Membership Number and LoyaltyID");
          errors.add(new Error(offerConstants.MEMBER_PROFILE_MISMATCH_ERROR_CODE,
              offerConstants.MEMBER_PROFILE_MISMATCH_ERROR_MESSAGE));
          throw new ValidationException(errors);
        } else {
          LOGGER.info("Calling member profile for loyalty number from request {}", queryParams.getMembershipNumber());
          memberProfileSummary = memberProfileDao.retrieveMemberProfile(queryParams.getMembershipNumber(),
              metadata);
          response.setMemberNumber(queryParams.getMembershipNumber());
        }
        if (memberProfileSummary != null) {
          LOGGER.info("Member Profile Response {}", memberProfileSummary);
          boolean levelCodeFlag = Optional.ofNullable(memberProfileSummary)
              .map(MemberProfileSummary::getProgram)
              .orElseGet(Collections::emptyList)
              .stream()
              .anyMatch(program -> offerConstants.SPRE.equals(program.getLevelCode())
                  || offerConstants.PLTN.equals(program.getLevelCode()));

          if (!levelCodeFlag) {
            LOGGER.info("Member is not PLTN or SPRE");
            errors.add(new Error(offerConstants.MEMBER_PROFILE_SPRE_ERROR_CODE,
                offerConstants.MEMBER_PROFILE_SPRE_ERROR_MESSAGE));
            throw new ValidationException(errors);
          }
        } else {
          LOGGER.info("MemberProfileSummary is null from member profile");
          errors.add(new Error(offerConstants.MEMBER_PROFILE_SPRE_ERROR_CODE,
              offerConstants.MEMBER_PROFILE_SPRE_ERROR_MESSAGE));
          throw new ValidationException(errors);
        }
      }
    } else {
      prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE);
      throw new ValidationException(errors);
    }
    return response;
  }

  private void checkQueryParam(QueryParams queryParams, List<Error> errors) {
    if (queryParams.getConfirmationNumber() == null || queryParams.getConfirmationNumber().isEmpty()
        || queryParams.getConfirmationNumber().length() < 6
        || queryParams.getConfirmationNumber().length() > 10
        || !StringUtils.isNumeric(queryParams.getConfirmationNumber())) {
      prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_MESSAGE);
      throw new ValidationException(errors);
    }
  }

  private void checkSegments(offerHotelReservation offerHotelReservation, List<Error> errors) {
    if (offerHotelReservation != null && offerHotelReservation.getRawData() != null) {
      try {
        if (isSegmentStatusIsCancelled(offerHotelReservation.getRawData())) {
          LOGGER.info("Reservation is cancelled, no active segments");
          prepareError(errors, offerConstants.MSG_NO_ACTIVE_SEGMENTS_ERROR_CODE,
              offerConstants.MSG_NO_ACTIVE_SEGMENTS_ERROR_MESSAGE);
          throw new ValidationException(errors);
        }
      } catch (JsonProcessingException e) {
        throw new RuntimeException(e);
      }
    }
  }

  private boolean isSegmentStatusIsCancelled(String rawData) throws JsonProcessingException {

    SynchronizeReservation response = offerObjectMapper.readValue(
        rawData, SynchronizeReservation.class);
    if (response != null) {
      return response.getData().getHotelReservation().getSegments().stream()
          .anyMatch(segment -> segment.getParentId() == null
              && AhpStatus.CL.getValue().equals(segment.getSegmentStatus().getValue()));
    }
    return false;
  }

  private List<Error> prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
    return errors;
  }

  private String parseConfimrationDate(String confirmationDate) {
    String result = StringUtils.EMPTY;
    DateFormat inputformatter = new SimpleDateFormat("yyyy-MM-dd");
    DateFormat outputFormatter = new SimpleDateFormat("MMM dd, yyyy");
    try {
      result = confirmationDate == null ? result : outputFormatter.format(inputformatter.parse(confirmationDate));
    } catch (ParseException e) {
      LOGGER.warn("Failed to parse date string: {}", result, e);
    }
    return result;
  }
}