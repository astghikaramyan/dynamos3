package com.xyz.offer.sync.kafka.util;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v2.reservations.AgencyDetails;
import com.xyz.enterprise.grs.event.v2.reservations.Email;
import com.xyz.enterprise.grs.event.v2.reservations.ExtCfNumber;
import com.xyz.enterprise.grs.event.v2.reservations.FormOfPaymentRes;
import com.xyz.enterprise.grs.event.v2.reservations.GuestsResInner;
import com.xyz.enterprise.grs.event.v2.reservations.HotelRes;
import com.xyz.enterprise.grs.event.v2.reservations.HotelReservationRes;
import com.xyz.enterprise.grs.event.v2.reservations.LoyaltyProgram;
import com.xyz.enterprise.grs.event.v2.reservations.PersonName;
import com.xyz.enterprise.grs.event.v2.reservations.ReservationIdsRes;
import com.xyz.enterprise.grs.event.v2.reservations.ReservationOwner;
import com.xyz.enterprise.grs.event.v2.reservations.Reservations;
import com.xyz.enterprise.grs.event.v2.reservations.Segment;
import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.offer.sync.kafka.common.offerKafkaConstants;
import com.xyz.offer.sync.kafka.dto.OfflineRes;

@Component
public class V2ProcessorUtil {
  private static final Logger LOGGER = LoggerFactory.getLogger(V2ProcessorUtil.class);

  private Integer findSRSegmentIndex(SyncReservationsRequest syncRes) {
    try {
      List<Segment> segments = Optional.ofNullable(syncRes)
          .map(SyncReservationsRequest::getReservations)
          .map(Reservations::getHotelReservation)
          .map(HotelReservationRes::getSegments)
          .map(Collection::stream)
          .orElse(Stream.empty()).toList();

      OptionalInt result = IntStream.range(0, segments.size())
          .filter(segment -> segments.get(segment).getParentId() == null)
          .findFirst();

      if (result.isPresent()) {
        return result.getAsInt();
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding segmentIndex {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private String findLoyaltyId(SyncReservationsRequest syncRes, Integer segmentHolderIndex) {
    String loyaltyId = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<GuestsResInner> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        LoyaltyProgram loyaltyProgram = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .findAny()
            .get().getLoyaltyProgram();
        if (loyaltyProgram != null) {
          loyaltyId = loyaltyProgram.getLoyaltyId();
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding LoyaltyId for V2 Reservation{} ", ExceptionUtils.getStackTrace(e));
    }
    return loyaltyId;
  }

  private String findEmail(SyncReservationsRequest syncRes, Integer segmentHolderIndex) {
    String email = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<GuestsResInner> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        List<Email> emails = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .findAny()
            .get().getEmails();
        if (emails != null) {
          email = emails.get(0).getAddress();
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding Email for V2 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return email;
  }

  private List<GuestsResInner> guestsResInnerList(SyncReservationsRequest syncRes) {

    Stream<GuestsResInner> guestsResInnerStream = Optional.ofNullable(syncRes)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getUserProfiles)
        .map(Collection::stream)
        .orElse(Stream.empty());

    if (guestsResInnerStream != null) {
      return guestsResInnerStream.toList();
    }
    return null;
  }

  private List<Segment> segmentList(SyncReservationsRequest syncRes) {

    Stream<Segment> segmentStream = Optional.ofNullable(syncRes)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getSegments)
        .map(Collection::stream)
        .orElse(Stream.empty());

    if (segmentStream != null) {
      return segmentStream.toList();
    }
    return null;
  }

  private String findPGivenName(SyncReservationsRequest syncRes, Integer segmentHolderIndex) {
    String givenName = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<GuestsResInner> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        givenName = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .map(GuestsResInner::getPersonName)
            .map(PersonName::getGivenName)
            .findFirst()
            .orElse(null);
      }

    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation FirstName V2 Reservation {} ",
          ExceptionUtils.getStackTrace(e));
    }
    return givenName;
  }

  private String findSurName(SyncReservationsRequest syncRes, Integer segmentHolderIndex) {
    String surName = null;
    try {
      List<Segment> segmentList = segmentList(syncRes);
      List<GuestsResInner> guestsResInners = guestsResInnerList(syncRes);
      if (segmentList != null && guestsResInners != null) {
        Integer segmentHolderId = segmentList.get(segmentHolderIndex).getSegmentHolderId();
        surName = guestsResInners.stream()
            .filter(GuestsResInner -> GuestsResInner.getId().equals(segmentHolderId))
            .map(GuestsResInner::getPersonName)
            .map(PersonName::getSurname)
            .findFirst()
            .orElse(null);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation LastName V2 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return surName;
  }

  private void getCheckInCheckOutDetails(SyncReservationsRequest syncReservationsRequest, OfflineRes offlineRes) {
    try {
      Optional.ofNullable(syncReservationsRequest)
          .map(SyncReservationsRequest::getReservations)
          .map(Reservations::getHotelReservation)
          .map(HotelReservationRes::getSegments)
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
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  Reservation CheckInCheckOutDetails for V2 Reservation {} ",
          ExceptionUtils.getStackTrace(e));
    }
  }

  private String getToken(SyncReservationsRequest syncReservationsRequest) {
    try {
      return Optional.ofNullable(syncReservationsRequest)
          .map(SyncReservationsRequest::getReservations)
          .map(Reservations::getHotelReservation)
          .map(HotelReservationRes::getSegments)
          .map(List::stream)
          .orElse(Stream.empty())
          .filter(segment -> segment.getParentId() == null)
          .map(Segment::getFormOfPayment)
          .filter(Objects::nonNull)
          .map(FormOfPaymentRes::getPaymentInfo)
          .filter(Objects::nonNull)
          .map(paymentInfoRes -> paymentInfoRes.getPaymentCard() != null ? paymentInfoRes.getPaymentCard() : null)
          .map(paymentCard -> paymentCard != null ? paymentCard.getCardNumber() : null)
          .map(cardNumber -> cardNumber != null ? cardNumber.getToken() : null)
          .filter(Objects::nonNull).findFirst().orElse(null);
    } catch (Exception e) {
      LOGGER.error("Exception while fetching  credit card token V2 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private void getIATA(SyncReservationsRequest syncReservationsRequest, OfflineRes offlineRes) {
    try {
      List<AgencyDetails> agencyDetails = Optional.ofNullable(syncReservationsRequest)
          .map(SyncReservationsRequest::getReservations)
          .map(Reservations::getHotelReservation)
          .map(HotelReservationRes::getSegments)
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
      LOGGER.error("Exception while fetching  Travel agent details V2 Reservation {} ", ExceptionUtils.getStackTrace(e));
    }
  }

  private String getCreateDate(SyncReservationsRequest syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getCreateDateTime)
        .orElse(null);
  }

  private String getCfNumber(SyncReservationsRequest syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getReservationIds)
        .map(ReservationIdsRes::getCfNumber)
        .orElse(null);
  }

  private String getCancellationNumber(SyncReservationsRequest syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getReservationIds)
        .map(ReservationIdsRes::getCxNumber)
        .orElse(null);
  }

  private Integer getImageId(SyncReservationsRequest syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getReservationIds)
        .map(ReservationIdsRes::getImageId)
        .orElse(null);
  }

  private String getThirdPartyConfirmationNm(SyncReservationsRequest syncReservationsRequest) {
    return Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getReservationIds)
        .map(ReservationIdsRes::getExtCfNumber)
        .map(ExtCfNumber::getNumber)
        .orElse(null);
  }

  private String isNotNull(String value) {
    if (StringUtils.isNotBlank(value)) {
      return value;
    }
    return StringUtils.EMPTY;
  }

  private String getHotelCode(SyncReservationsRequest syncReservationsRequest) {
    Optional value = Optional.ofNullable(syncReservationsRequest)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getHotels)
        .map(Collection::stream)
        .orElse(Stream.empty())
        .map(HotelRes::getPropertyCode)
        .findFirst();
    if (value.isPresent()) {
      return (String) value.get();
    }
    return null;
  }

  public String formatDate(String date) {
    //2022-08-16t13:56:19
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

  public void fetchReservationDetails(SyncReservationsRequest syncReservationsRequest,
                                      OfflineRes offlineRes) {
    LOGGER.debug("Started processing the V2 reservation details");
    String createDate = getCreateDate(syncReservationsRequest);
    if (createDate != null) {
      createDate = formatDate(createDate);
      offlineRes.setCreateDate(createDate);
    }
    offlineRes.setHotelCode(isNotNull(getHotelCode(syncReservationsRequest)).toLowerCase());
    Integer imageId = getImageId(syncReservationsRequest);
    if (imageId != null) {
      offlineRes.setImageId(imageId);
    }
    offlineRes.setConfirmationNumber(isNotNull(getCfNumber(syncReservationsRequest)).toLowerCase());
    offlineRes.setCancellationNumber(isNotNull(getCancellationNumber(syncReservationsRequest)));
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
      offlineRes.setEmail(isNotNull(findEmail(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setGivenName(isNotNull(findPGivenName(syncReservationsRequest, segmentIndex)).toLowerCase());
      offlineRes.setSurName(isNotNull(findSurName(syncReservationsRequest, segmentIndex)).toLowerCase());
    }
  }
}
