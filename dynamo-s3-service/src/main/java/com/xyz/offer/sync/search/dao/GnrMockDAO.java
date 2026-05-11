package com.xyz.offer.sync.search.dao;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import com.xyz.offer.sync.cru.common.QueryParams;
import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.cru.dao.HCMDao;
import com.xyz.offer.sync.cru.model.response.CustomerRoomUpgradeResponse;
import com.xyz.offer.sync.cru.model.response.LookupCRUResultStayDates;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.search.common.ReservationEnum;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.util.SearchProcessorFactory;

@Component
public class offerMockDAO {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerMockDAO.class);

  private static final String[] CORP_ROLES_WITH_ACCESS = {"CORPORATE_PRICING_MGMT",
      "CORPORATE_RESERVATION_SUPERVISOR",
      "CORPORATE_HOTEL_OPERATIONS_SUPPORT",
      "CORPORATE_RMH",
      "CORPORATE_RESERVATION"};
  private static final String[] HOTEL_ROLES_WITH_ACCESS = {
      "HOTEL_MANAGEMENT",
      "REVENUE_MANAGEMENT",
      "ROOMS_DIVISION_MANAGEMENT",
      "FRONT_DESK_MANAGEMENT",
      "RESERVATIONS"
  };
  private static String SUCCESS = "{\n"
      + "  \"userPermission\": {\n"
      + "    \"permission\": {\n"
      + "      \"canAccess\": true,\n"
      + "      \"canViewPII\": true,\n"
      + "      \"canSendFolio\": true,\n"
      + "      \"canSendGRU\": false,\n"
      + "      \"isAdmin\": false\n"
      + "    },\n"
      + "    \"aclType\": \"USE_LIST\",\n"
      + "    \"acls\": [\n"
      + "      \"ATLCP\",\n"
      + "      \"ATLFR\"\n"
      + "    ]\n"
      + "  }\n"
      + "}";

  private static final String USERPERMISSION_RESPONSE_ERROR = "/userpermission/error.json";

  @Autowired
  private SearchProcessorFactory processorFactory;

  @Autowired
  private HCMDao hcmDao;

  public ChangeLog compare(String currentImage, String previousImage, String xyzTransactionId) {
    if (StringUtils.contains(xyzTransactionId, "rrt")) {
      xyzTransactionId = "V2";
    }
    return processorFactory.getVersion(ReservationEnum.valueOf(xyzTransactionId))
        .compare(currentImage, previousImage);
  }

  public String findReservations(String xyzTransactionId) {
    String returnString = null;
    Map<String, String> reservationMap = new HashMap<>();
    BufferedReader br = null;
    InputStream is = null;
    try {
      ClassLoader classloader = Thread.currentThread().getContextClassLoader();
      is = classloader.getResourceAsStream("mock.csv");
      br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
      String line = null;
      while ((line = br.readLine()) != null) {
        String[] str = line.split(",", 2);
        if (str.length > 0) {
          if (str[0] != null && str[1] != null) {
            reservationMap.put(str[0], str[1]);
          }
        }
      }
      if (reservationMap != null && !reservationMap.isEmpty()) {
        returnString = reservationMap.get(xyzTransactionId);
      }
    } catch (Exception ex) {
      LOGGER.error("Exception while loading and parsing mock file {} ", ExceptionUtils.getStackTrace(ex));
    } finally {
      try {
        if (br != null) {
          br.close();
        }
        if (is != null) {
          is.close();
        }
      } catch (Exception e) {
        LOGGER.error("Exception while closing the resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return returnString;
  }

  public String retrieveReservations(String xyzTransactionId) {
    String returnString = null;
    Map<String, String> reservationMap = new HashMap<>();
    BufferedReader br = null;
    InputStream is = null;
    try {
      ClassLoader classloader = Thread.currentThread().getContextClassLoader();
      is = classloader.getResourceAsStream("mockRetrieve.csv");
      br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
      String line = null;
      while ((line = br.readLine()) != null) {
        String[] str = line.split(",", 2);
        if (str.length > 0) {
          if (str[0] != null && str[1] != null) {
            reservationMap.put(str[0], str[1]);
          }
        }
      }
      if (!CollectionUtils.isEmpty(reservationMap)) {
        returnString = reservationMap.get(xyzTransactionId);
      }
    } catch (Exception ex) {
      LOGGER.error("Exception while loading and parsing mock file {} ", ExceptionUtils.getStackTrace(ex));
    } finally {
      try {
        if (br != null) {
          br.close();
        }
        if (is != null) {
          is.close();
        }
      } catch (Exception e) {
        LOGGER.error("Exception while closing the resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return returnString;
  }

  public Object getUserPermissions(String xyzPingToken, offerHeaders offerHeaders) throws IOException {
    UserPermissionsResult response = null;
    if (xyzPingToken != null
        && Arrays.stream(CORP_ROLES_WITH_ACCESS).anyMatch(role -> role.equals(offerHeaders.getxyzUserRole()))) {
      response = convertUserPermissionsResult();
      response.getUserPermission().getPermission().setCanAccess(true);
      response.getUserPermission().getPermission().setCanViewPII(true);
      response.getUserPermission().getPermission().setCanSendFolio(true);

    } else if (xyzPingToken != null
        && Arrays.stream(HOTEL_ROLES_WITH_ACCESS).anyMatch(role -> role.equals(offerHeaders.getxyzUserRole()))) {
      response = convertUserPermissionsResult();
      response.getUserPermission().getPermission().setCanAccess(true);
      response.getUserPermission().getPermission().setCanViewPII(true);
      response.getUserPermission().getPermission().setCanSendFolio(true);
      response.getUserPermission().getPermission().setCanSendGRU(true);
    } else {
      response = convertUserPermissionsResult();
      response.getUserPermission().getPermission().setCanAccess(false);
      response.getUserPermission().getPermission().setCanViewPII(false);
      response.getUserPermission().getPermission().setCanSendFolio(false);
    }

    return response;
  }

  public UserPermissionsResult convertUserPermissionsResult() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    return mapper.readValue(SUCCESS, UserPermissionsResult.class);
  }

  public <T> T loadFileAndMap(String path, Class<T> clazz) throws IOException {
    String file = loadFile(path);
    return objectMapper().readValue(file, clazz);
  }

  public String loadFile(String path) throws IOException {
    File file = new File(getClass().getResource(SUCCESS).getPath());

    return FileUtils.readFileToString(file);
  }

  public static ObjectMapper objectMapper() {
    return new ObjectMapper().registerModule(new JSR310Module())
        .setSerializationInclusion(JsonInclude.Include.NON_EMPTY)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
  }

  public Object lookupCRU(String xyzPingToken, RequestMetadata metadata) {

    CustomerRoomUpgradeResponse response = new CustomerRoomUpgradeResponse();
    QueryParams queryParams = metadata.getQueryParams();

    List<Error> errorList = validateQueryParams(queryParams, response);
    if (!errorList.isEmpty()) {
      return errorList;
    }
    response.setConfirmationNumber(queryParams.getConfirmationNumber());
    response.setConfirmationDate(queryParams.getConfirmationDate());
    response.setMemberNumber(queryParams.getMembershipNumber());
    response.setGuestName("Daniel");
    response.setGuestEmail("Alexander");
    response.setHotel("ATLCP");

    LookupCRUResultStayDates stayDates = new LookupCRUResultStayDates();
    stayDates.setStart("2025-01-01");
    stayDates.setEnd("2025-01-10");
    response.setStayDates(stayDates);

    response.setSampleEmailMessage("You'll be with us again soon, and we couldn't be happier. "
        + "We wanted to let you know we've upgraded\n"
        + "your room to make sure you have a wonderful stay. Let us know if we can do anything for you when\n"
        + "you arrive. As always, thanks so much for choosing us. Thank you for your Loyalty See you soon,\n"
        + "xyz@ Rewards Club\n");

    return response;
  }

  private List<Error> validateQueryParams(QueryParams queryParams, CustomerRoomUpgradeResponse response) {
    List<Error> errors = new ArrayList<>();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    if (queryParams.getEventType() == null || queryParams.getEventType().isEmpty()) {
      return prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE);
    }
    if (queryParams.getEventType() != null && !"roomUpgrade".equalsIgnoreCase(queryParams.getEventType())) {
      return prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE);
    }
    if (queryParams.getConfirmationNumber() == null || queryParams.getConfirmationNumber().isEmpty()
        || queryParams.getConfirmationNumber().length() < 6
        || queryParams.getConfirmationNumber().length() > 10 || !StringUtils.isNumeric(queryParams.getConfirmationNumber())
        || queryParams.getMembershipNumber() == null || queryParams.getMembershipNumber().isEmpty()
        || queryParams.getMembershipNumber().length() < 6
        || queryParams.getMembershipNumber().length() > 10 || !StringUtils.isNumeric(queryParams.getMembershipNumber())) {
      return prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE);
    }
    if (queryParams.getConfirmationDate() != null) {
      try {
        LocalDate confirmationDate = LocalDate.parse(queryParams.getConfirmationDate(), formatter);
        if (confirmationDate.isBefore(LocalDate.now())) {
          return prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE,
              "Sorry, this email can only be sent up to 24 hrs before the hotel check-in time.");
        }
      } catch (DateTimeParseException e) {
        return prepareError(errors, offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE,
            offerConstants.MSG_INCOMPLETE_DATA_ERROR_CODE);
      }
    }

    return errors;
  }

  private List<Error> prepareError(List<Error> errors, String errorCode, String message) {
    errors.add(new Error(errorCode, message));
    return errors;
  }
}
