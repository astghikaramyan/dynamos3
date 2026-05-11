package com.xyz.offer.sync.kafka.util;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v3.reservations.AgencyDetails;
import com.xyz.enterprise.grs.event.v3.reservations.DataRetrieveRes;
import com.xyz.enterprise.grs.event.v3.reservations.Email;
import com.xyz.enterprise.grs.event.v3.reservations.ExtCfNumber;
import com.xyz.enterprise.grs.event.v3.reservations.FormOfPaymentRes;
import com.xyz.enterprise.grs.event.v3.reservations.HotelRes;
import com.xyz.enterprise.grs.event.v3.reservations.HotelReservationRetrieveRes;
import com.xyz.enterprise.grs.event.v3.reservations.LoyaltyProgram;
import com.xyz.enterprise.grs.event.v3.reservations.PersonName;
import com.xyz.enterprise.grs.event.v3.reservations.RatePlanRes;
import com.xyz.enterprise.grs.event.v3.reservations.ReservationIdsRes;
import com.xyz.enterprise.grs.event.v3.reservations.ReservationLinks;
import com.xyz.enterprise.grs.event.v3.reservations.ReservationOwner;
import com.xyz.enterprise.grs.event.v3.reservations.Segment;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.enterprise.grs.event.v3.reservations.Telephone;
import com.xyz.enterprise.grs.event.v3.reservations.UserProfileRes;
import com.xyz.offer.sync.kafka.common.offerKafkaConstants;
import com.xyz.offer.sync.kafka.dto.OfflineRes;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.util.DynamoCommonUtil;

@Component
public class V3ProcessorUtil {
  private static final Logger LOGGER = LoggerFactory.getLogger(V3ProcessorUtil.class);
  private static final String RESERVATION_SUB_TYPE_DB = "DB";

  private String isNotNull(String value) {
    if (StringUtils.isNotBlank(value)) {
      return value;
    }
    return StringUtils.EMPTY;
  }

  public String formatDate(String date) {
    SimpleDateFormat sm = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    try {
      Date da = (Date) sdf.parse(date.toUpperCase());
      date = sm.format(da);
    } catch (Exception e) {
      LOGGER.error("Exception while parsing the date format {} ", ExceptionUtils.getStackTrace(e));
    }
    return date;
  }

  public void fetchReservationDetails(SynchronizeReservation syncReservationsRequest,
                                      OfflineRes offlineRes) {

    String createDate = getCreateDate(syncReservationsRequest);
    if (createDate != null) {
      createDate = formatDate(createDate);
      offlineRes.setCreateDate(createDate);
    }
    offlineRes.setHotelCode(isNotNull(getHotelCode(syncReservationsRequest)).toLowerCase());
    offlineRes.setRatePlanCode(isNotNull(getRatePlanCode(syncReservationsRequest)).toLowerCase());
    Integer imageId = getImageId(syncReservationsRequest);
    if (imageId != null) {
      offlineRes.setImageId(imageId);
    }
    offlineRes.setConfirmationNumber(isNotNull(getCfNumber(syncReservationsRequest)).toLowerCase());
    offlineRes.setCancellationNumber(isNotNull(getCancellationNumber(syncReservationsRequest)).toLowerCase());
    offlineRes.setThirdPartyConfirmationNumber(isNotNull(getThirdPartyConfirmationNm(syncReservationsRequest))
        .toLowerCase());
    getCheckInCheckOutDetails(syncReservationsRequest, offlineRes);
    offlineRes.setToken(isNotNull(getToken(syncReservationsRequest)).toLowerCase());
    getIATA(syncReservationsRequest, offlineRes);
    Integer segmentIndex = findSRSegmentIndex(syncReservationsRequest);
    LOGGER.debug("Segment Index for CNF_NBR = {} , SEG_INDEX = {} ",
        offlineRes.getConfirmationNumber(), segmentIndex);
    if (segmentIndex != null) {
      offlineRes.setLoyaltyId(isNotNull(findLoyaltyId(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setTapAgentId(isNotNull(findTapAgentLoyaltyId(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setEmail(isNotNull(findEmail(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setGivenName(isNotNull(findPGivenName(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setSurName(isNotNull(findSurName(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setLinkId(isNotNull(findLinkId(syncReservationsRequest)));
      offlineRes.setLinkType(isNotNull(findLinkType(syncReservationsRequest)));
      offlineRes.setReservationSubType(isNotNull(findReservationSubType(
          syncReservationsRequest,segmentIndex)));
      offlineRes.setPhone(isNotNull(findPhoneNumber(syncReservationsRequest, segmentIndex)));
      offlineRes.setLast4CreditCardDigits(isNotNull(findLast4CreditCardDigits(syncReservationsRequest, segmentIndex)));
    }
  }

  public String findTapAgentLoyaltyId(SynchronizeReservation syncReservation, Integer segmentIndex) {
    try {
      String reservationSubType = findReservationSubType(syncReservation, segmentIndex);
      if (reservationSubType == null || !reservationSubType.contains(RESERVATION_SUB_TYPE_DB)) {
        LOGGER.debug("ReservationSubType does not contain 'DB', skipping TAP agent loyalty ID lookup");
        return null;
      }

      List<UserProfileRes> userProfiles = guestsResInnerList(syncReservation);
      if (userProfiles == null) {
        LOGGER.debug("User profiles list is null");
        return null;
      }

      for (UserProfileRes profile : userProfiles) {
        if (profile != null && profile.getExternalProfileIds() != null) {
          boolean isTapAgent = profile.getExternalProfileIds().stream()
                  .anyMatch(extId -> extId != null
                          && (offerConstants.IS_DESTINED_AGENT.equals(extId.getType())
                          || offerConstants.IS_TAP_AGENT.equals(extId.getType()))
                          && Boolean.parseBoolean(extId.getValue()));

          if (isTapAgent && profile.getLoyaltyProgram() != null) {
            String loyaltyId = profile.getLoyaltyProgram().getLoyaltyId();
            LOGGER.debug("Found TAP agent loyalty ID: {}", loyaltyId);
            return loyaltyId;
          }
        }
      }

      LOGGER.debug("No TAP agent loyalty ID found");
      return null;
    } catch (Exception e) {
      LOGGER.error("Exception while finding TAP agent loyalty ID: {}", ExceptionUtils.getStackTrace(e));
      return null;
    }
  }

  private String findReservationSubType(SynchronizeReservation syncReservationsRequest, Integer segmentIndex) {
    String reservationSubType = null;
    try {
      List<Segment> segmentList = segmentList(syncReservationsRequest);
      if (segmentList != null) {
        reservationSubType = segmentList.stream()
            .filter(segment -> segment.getParentId() == null)
            .map(Segment::getCustomData)
            .filter(Objects::nonNull)
            .map(customData -> customData.getReservationSubType())
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .collect(Collectors.joining(","));
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation SubType V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return reservationSubType;
  }

  private String findLinkId(SynchronizeReservation syncReservationsRequest) {
    String linkId = null;
    Optional<ReservationLinks> reservationLink = Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getLinks)
        .flatMap(links -> links.stream()
            .filter(link -> link.getId() != null)
            .findFirst());

    if (reservationLink.isPresent()) {
      linkId = reservationLink.get().getId();
    }
    return linkId;
  }

  private String findLinkType(SynchronizeReservation syncReservationsRequest) {
    String linkType = null;
    Optional<ReservationLinks> reservationLink = Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getLinks)
        .flatMap(links -> links.stream()
            .filter(link -> link.getType() != null)
            .findFirst());

    if (reservationLink.isPresent()) {
      linkType = reservationLink.get().getType().getValue();
    }
    return linkType;
  }

  private String findPhoneNumber(SynchronizeReservation syncRes, Integer segmentHolderIndex) {
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<UserProfileRes> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        List<Telephone> telephones = guestsResInners.stream()
            .filter(guest -> guest.getId().equals(segmentHolderId))
            .findAny()
            .map(UserProfileRes::getTelephones)
            .orElse(Collections.emptyList());

        return telephones.isEmpty() ? null : telephones.get(0).getNumber();
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding phone number for V3 Reservation: {}", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private String findLoyaltyId(SynchronizeReservation syncRes, Integer segmentHolderIndex) {

    String loyaltyId = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<UserProfileRes> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        LoyaltyProgram loyaltyProgram = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .findAny().get().getLoyaltyProgram();
        if (loyaltyProgram != null) {
          loyaltyId = loyaltyProgram.getLoyaltyId();
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding LoyaltyId V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return loyaltyId;
  }

  private List<UserProfileRes> guestsResInnerList(SynchronizeReservation syncRes) {

    Stream<UserProfileRes> userProfileResStream = Optional.ofNullable(syncRes)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getUserProfiles)
        .map(Collection::stream).orElse(Stream.empty());

    if (userProfileResStream != null) {
      return userProfileResStream.toList();
    }
    return null;
  }

  private List<Segment> segmentList(SynchronizeReservation syncRes) {

    Stream<Segment> segmentStream = Optional.ofNullable(syncRes)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getSegments)
        .map(Collection::stream).orElse(Stream.empty());
    if (segmentStream != null) {
      return segmentStream.toList();
    }
    return null;
  }

  private String findEmail(SynchronizeReservation syncRes, Integer segmentHolderIndex) {
    String email = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<UserProfileRes> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        List<Email> emails = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .findAny().get().getEmails();
        if (emails != null) {
          email = emails.get(0).getAddress();
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding Email for V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return email;
  }

  private String findPGivenName(SynchronizeReservation syncRes, Integer segmentHolderIndex) {

    String givenName = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<UserProfileRes> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        givenName = guestsResInners.stream().filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .map(UserProfileRes::getPersonName)
            .map(PersonName::getGivenName).findFirst().orElse(null);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation FirstName V3 Reservation {} ",
          ExceptionUtils.getStackTrace(e));
    }
    return givenName;
  }

  private String findSurName(SynchronizeReservation syncRes, Integer segmentHolderIndex) {

    String surName = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<UserProfileRes> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        surName = guestsResInners.stream().filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .map(UserProfileRes::getPersonName)
            .map(PersonName::getSurname).findFirst().orElse(null);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation LastName V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return surName;
  }

  private Integer findSRSegmentIndex(SynchronizeReservation syncRes) {

    List<Segment> segments =
        Optional.ofNullable(syncRes)
            .map(SynchronizeReservation::getData)
            .map(DataRetrieveRes::getHotelReservation)
            .map(HotelReservationRetrieveRes::getSegments)
            .map(Collection::stream)
            .orElse(Stream.empty()).toList();

    OptionalInt result = IntStream.range(0, segments.size())
        .filter(segment -> segments.get(segment).getParentId() == null)
        .findFirst();

    if (result.isPresent()) {
      return result.getAsInt();
    }
    return null;
  }

  private void getIATA(SynchronizeReservation syncReservationsRequest, OfflineRes offlineRes) {
    try {
      List<AgencyDetails> agencyDetails = Optional.ofNullable(syncReservationsRequest)
          .map(SynchronizeReservation::getData)
          .map(DataRetrieveRes::getHotelReservation)
          .map(HotelReservationRetrieveRes::getSegments)
          .map(List::stream)
          .orElse(Stream.empty())
          .filter(segment -> segment.getParentId() == null)
          .map(Segment::getOwner)
          .filter(Objects::nonNull)
          .map(ReservationOwner::getAgencyDetails).toList();

      final boolean present = Optional.ofNullable(agencyDetails).filter(Objects::nonNull).isPresent();

      if (present) {
        agencyDetails.stream()
            .filter(Objects::nonNull)
            .forEach(travelAgencyInformation -> travelAgencyInformation.getIdentifiers()
                .forEach(agencyIdentifiers -> {
                  if (agencyIdentifiers != null
                      && offerKafkaConstants.IATA.equalsIgnoreCase(agencyIdentifiers.getType().getValue())) {
                    offlineRes.setIata(agencyIdentifiers.getId().toLowerCase());
                  }
                })
          );
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Travel agent details V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
  }

  private String getToken(SynchronizeReservation syncReservationsRequest) {
    try {
      return Optional.ofNullable(syncReservationsRequest)
          .map(SynchronizeReservation::getData)
          .map(DataRetrieveRes::getHotelReservation)
          .map(HotelReservationRetrieveRes::getSegments)
          .map(List::stream)
          .orElse(Stream.empty())
          .filter(segment -> segment.getParentId() == null)
          .filter(Objects::nonNull)
          .map(Segment::getFormOfPayment)
          .filter(Objects::nonNull)
          .map(FormOfPaymentRes::getPaymentInfo)
          .filter(Objects::nonNull)
          .map(paymentInfoRes -> paymentInfoRes.getPaymentCard() != null ? paymentInfoRes.getPaymentCard() : null)
          .map(paymentCard -> paymentCard != null ? paymentCard.getCardNumber() : null)
          .map(cardNumber -> cardNumber != null ? cardNumber.getToken() : null)
          .filter(Objects::nonNull).findFirst().orElse(null);
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  credit card token V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private String findLast4CreditCardDigits(SynchronizeReservation syncReservationsRequest, Integer segmentHolderIndex) {
    try {
      return Optional.ofNullable(syncReservationsRequest)
              .map(SynchronizeReservation::getData)
              .map(DataRetrieveRes::getHotelReservation)
              .map(HotelReservationRetrieveRes::getSegments).stream().flatMap(Collection::stream)
              .filter(segment -> segment.getParentId() == null)
              .skip(segmentHolderIndex != null ? segmentHolderIndex : 0)
              .map(Segment::getFormOfPayment)
              .filter(Objects::nonNull)
              .map(FormOfPaymentRes::getPaymentInfo)
              .filter(Objects::nonNull)
              .map(paymentInfoRes -> paymentInfoRes.getPaymentCard() != null ? paymentInfoRes.getPaymentCard() : null)
              .map(paymentCard -> paymentCard != null ? paymentCard.getCardNumber() : null)
              .map(cardNumber -> cardNumber != null && cardNumber.getToken() != null ? cardNumber.getToken() : null)
              .filter(Objects::nonNull)
              .map(DynamoCommonUtil::getLast4CreditCardDigits)
              .filter(Objects::nonNull)
              .findFirst()
              .orElse(null);
    } catch (Exception e) {
      LOGGER.error("Exception while fetching last 4 credit card digits V3 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private void getCheckInCheckOutDetails(SynchronizeReservation syncReservationsRequest, OfflineRes offlineRes) {
    Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getSegments)
        .map(Collection::stream)
        .orElse(Stream.empty())
        .forEach(segment -> {
          if (segment.getParentId() == null) {
            if (segment.getStart() != null) {
              offlineRes.setCheckInDate(segment.getStart().toString().toLowerCase());
            }
            if (segment.getEnd() != null) {
              offlineRes.setCheckOutDate(segment.getEnd().toString().toLowerCase());
            }
          }
        });
  }

  private String getHotelCode(SynchronizeReservation syncReservationsRequest) {
    Optional value = Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getHotels)
        .map(Collection::stream)
        .orElse(Stream.empty())
        .map(HotelRes::getPropertyCode).findFirst();
    if (value.isPresent()) {
      return (String) value.get();
    }
    return null;
  }

  private String getRatePlanCode(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getRatePlans)
        .orElse(Collections.emptyList())
        .stream()
        .map(RatePlanRes::getCode)
        .findFirst()
        .orElse(null);
  }

  private String getCreateDate(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getCreationDateTime)
        .orElse(null);
  }

  private String getCfNumber(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getReservationIds)
        .map(ReservationIdsRes::getCfNumber)
        .orElse(null);
  }

  private String getCancellationNumber(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getReservationIds)
        .map(ReservationIdsRes::getCxNumber)
        .orElse(null);
  }

  private Integer getImageId(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getReservationIds)
        .map(ReservationIdsRes::getImageId)
        .orElse(null);
  }

  private String getThirdPartyConfirmationNm(SynchronizeReservation syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getReservationIds)
        .map(ReservationIdsRes::getExtCfNumber)
        .map(ExtCfNumber::getNumber)
        .orElse(null);
  }
}
