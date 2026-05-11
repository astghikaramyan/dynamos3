package com.xyz.offer.sync.search.service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.grs.event.v2.reservations.HotelReservationRes;
import com.xyz.enterprise.grs.event.v2.reservations.Reservations;
import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.enterprise.grs.event.v3.reservations.DataRetrieveRes;
import com.xyz.enterprise.grs.event.v3.reservations.HotelRes;
import com.xyz.enterprise.grs.event.v3.reservations.HotelReservationRetrieveRes;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.CurrencyConversionResponse;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;
import com.xyz.offer.sync.search.refData.CurrencyDao;

@Component
@Profile("!dev")
public class CurrencyService {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(CurrencyService.class);

  @Value("${refdata.currency.endpoint.url}")
  private String refdataCurrencyUrl;

  @Autowired
  private RestTemplate offerRestTemplate;

  @Autowired
  private ObjectMapper offerObjectMapper;

  @Autowired
  @Qualifier("currencyDaoCached")
  private CurrencyDao currencyDao;

  public String getCurrencyConverterValue(Map<String, String> currencyDetailMap) {
    LOGGER.debug("Calling External API for currency conversion");
    String currencyRate = null;
    String propertyCurrency = currencyDetailMap.get(offerConstants.PROPERTY_CURRENCY);
    String checkOutDate = currencyDetailMap.get(offerConstants.CHECK_OUT_DATE1);

    try {
      LOGGER.debug("Call ref_data service to get the currency details");
      if (StringUtils.isBlank(propertyCurrency) || StringUtils.isBlank(checkOutDate)) {
        LOGGER.info("Current rate converter validation failed "
            + "either propertyCurrency or checkOutDate value is null {} {}", propertyCurrency, checkOutDate);
        return currencyRate;
      }
      checkOutDate = validatecheckoutdate(checkOutDate);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
      headers.set(offerConstants.HEADER_CACHE_CONTROL, offerConstants.HEADER_CACHE_CONTROL_VALUE);
      headers.set(offerConstants.HEADER_xyz_LANGUAGE, offerConstants.HEADER_xyz_LANGUAGE_VALUE);

      Map<String, Object> requestMap = new HashMap<>();
      requestMap.put(offerConstants.SOURCE_CURRENCY_CODE, propertyCurrency);
      requestMap.put(offerConstants.DEST_CURRENCY_CODE, offerConstants.USD);
      requestMap.put(offerConstants.DATE, checkOutDate);

      HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestMap, headers);
      ResponseEntity<CurrencyConversionResponse> response = offerRestTemplate
          .exchange(refdataCurrencyUrl, HttpMethod.POST, entity, CurrencyConversionResponse.class);
      if (response != null && response.getBody() != null) {
        currencyRate = response.getBody().getRate();
      }
    } catch (RestClientException e) {
      LOGGER.error("Ref_data Service call failed. Couldn't retrieve currency details {}", ExceptionUtils.getStackTrace(e));
    }
    return currencyRate;
  }

  private String validatecheckoutdate(String date) {
    try {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      Date date1 = sdf.parse(date);
      Date date2 = sdf.parse(String.valueOf(LocalDateTime.now()));

      if (date1.after(date2)) {
        LOGGER.info("Check_out date is greater than today's Date {} ", date1);
        return sdf.format(date2);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while validating checkOut date for currency Rate {} ", ExceptionUtils.getStackTrace(e));
    }
    return date;
  }

  public void setUsdCurrency(offerReservationRetrieveResponse offerRes) {
    if (offerRes != null && offerRes.getResults() != null && offerRes.getResults().size() > 0) {
      String rawData = offerRes.getResults().get(0).getRawData();
      String version = offerRes.getResults().get(0).getVersion();
      String checkOutDate = offerRes.getResults().get(0).getCheckOutDate();
      Map<String, String> reservationDetails = null;
      if (StringUtils.equalsIgnoreCase(version, offerConstants.VERSION_V_2)) {
        reservationDetails = getV2(rawData, checkOutDate);
      } else {
        reservationDetails = getV3(rawData, checkOutDate);
      }
      String currencyRate = null;
      if (reservationDetails != null) {
        if (reservationDetails.get(offerConstants.PROPERTY_CURRENCY) != null
            && org.apache.commons.lang3.StringUtils.equalsAnyIgnoreCase(offerConstants.USD,
            reservationDetails.get(offerConstants.PROPERTY_CURRENCY))) {
          //No need to call external API if it USD to USD currency
          LOGGER.info("Reservation created with USD Currency no need to call currency conversion API again");
          currencyRate = offerConstants.DEFAULT_CURRENCY;
        } else {
          LOGGER.info("Reservation created with Non-USD Currency and need to call currency conversion API {} ",
              reservationDetails);
          currencyRate = currencyDao.getCurrencyConverterValue(reservationDetails);
        }
        if (currencyRate != null) {
          offerRes.setUsdConversionFactor(currencyRate);
        }
      }
    }
  }

  private Map<String, String> getV2(String rawData, String checkOutDate) {
    Map<String, String> currencyDetailsMap = new HashMap<>();
    try {
      SyncReservationsRequest syncRes = offerObjectMapper.readValue(rawData, SyncReservationsRequest.class);
      String propertyCurrency = v2PropertyCurrency(syncRes);
      currencyDetailsMap.put("propertyCurrency", propertyCurrency);
      currencyDetailsMap.put("checkOutDate", checkOutDate);
    } catch (Exception e) {
      LOGGER.error("Exception while loading V2 rawData {} ", ExceptionUtils.getStackTrace(e));
    }
    return currencyDetailsMap;
  }

  private Map<String, String> getV3(String rawData, String checkOutDate) {
    Map<String, String> currencyDetailsMap = new HashMap<>();
    try {
      SynchronizeReservation syncRes = offerObjectMapper.readValue(rawData, SynchronizeReservation.class);
      String propertyCurrency = v3PropertyCurrency(syncRes);
      currencyDetailsMap.put("propertyCurrency", propertyCurrency);
      currencyDetailsMap.put("checkOutDate", checkOutDate);
    } catch (Exception e) {
      LOGGER.error("Exception while loading V3 rawData {} ", ExceptionUtils.getStackTrace(e));
    }
    return currencyDetailsMap;
  }

  private String v3PropertyCurrency(SynchronizeReservation syncRes) {
    String propertyCurrencyCode = null;

    List<HotelRes> hotelRes = Optional.ofNullable(syncRes)
        .map(SynchronizeReservation::getData)
        .map(DataRetrieveRes::getHotelReservation)
        .map(HotelReservationRetrieveRes::getHotels)
        .orElse(null);

    if (hotelRes != null) {
      for (com.xyz.enterprise.grs.event.v3.reservations.HotelRes hotelRes1 : hotelRes) {
        if (hotelRes1.getPropertyCode() != null) {
          propertyCurrencyCode = hotelRes1.getPropertyCurrency();
        }
      }
    }
    return propertyCurrencyCode;
  }

  private String v2PropertyCurrency(SyncReservationsRequest syncRes) {
    String propertyCurrencyCode = null;

    List<com.xyz.enterprise.grs.event.v2.reservations.HotelRes> hotelResList = Optional.ofNullable(syncRes)
        .map(SyncReservationsRequest::getReservations)
        .map(Reservations::getHotelReservation)
        .map(HotelReservationRes::getHotels)
        .orElse(null);

    if (hotelResList != null) {
      for (com.xyz.enterprise.grs.event.v2.reservations.HotelRes hotelRes1 : hotelResList) {
        if (hotelRes1.getPropertyCode() != null) {
          propertyCurrencyCode = hotelRes1.getPropertyCurrency();
        }
      }
    }
    return propertyCurrencyCode;
  }
}
