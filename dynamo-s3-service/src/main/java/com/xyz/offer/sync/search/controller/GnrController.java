package com.xyz.offer.sync.search.controller;

import java.io.IOException;
import java.util.List;

import javax.ws.rs.QueryParam;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xyz.enterprise.reservation.model.v3.xyz.response.Errors;
import com.xyz.offer.sync.cru.common.QueryParams;
import com.xyz.offer.sync.cru.common.RequestMetadata;
import com.xyz.offer.sync.cru.model.response.CustomerRoomUpgradeResponse;
import com.xyz.offer.sync.cru.service.CustomerRoomUpgradeService;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermission;
import com.xyz.offer.sync.rolesAndPermission.common.RolePermissions;
import com.xyz.offer.sync.rolesAndPermission.dao.CommEsbDao;
import com.xyz.offer.sync.rolesAndPermission.exception.HRPException;
import com.xyz.offer.sync.rolesAndPermission.model.request.offerRolePermissionRequest;
import com.xyz.offer.sync.rolesAndPermission.model.request.comm.CommNotificationRequest;
import com.xyz.offer.sync.rolesAndPermission.model.request.comm.RoomUpgrade;
import com.xyz.offer.sync.rolesAndPermission.model.response.offerRolePermissionResponse;
import com.xyz.offer.sync.rolesAndPermission.model.response.UserPermissionsResult;
import com.xyz.offer.sync.rolesAndPermission.service.offerPermissionService;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.exception.Error;
import com.xyz.offer.sync.search.exception.ValidationException;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.EnrollmentResponse;
import com.xyz.offer.sync.search.model.response.offerErrorResponse;
import com.xyz.offer.sync.search.model.response.offerReservationResponse;
import com.xyz.offer.sync.search.model.response.offerReservationRetrieveResponse;
import com.xyz.offer.sync.search.model.response.TapReservationResponse;
import com.xyz.offer.sync.search.searchConstants.ApiHeaders;
import com.xyz.offer.sync.search.service.offerMockService;
import com.xyz.offer.sync.search.service.offerService;
import com.xyz.offer.sync.search.util.LoggingUtil;
import com.xyz.offer.sync.search.validator.offerHeaderValidator;
import com.xyz.offer.sync.search.validator.offerImageComparisonRequestValidator;
import com.xyz.offer.sync.search.validator.offerResponseValidator;
import com.xyz.offer.sync.search.validator.offerRetrieveValidator;
import com.xyz.offer.sync.search.validator.offerValidator;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/")
@Profile("!dev")
public class offerController {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerController.class);
  public static final String FALSE = "false";
  public static final String TRUE = "true";
  public static final String PATH_PERMISSIONS = "/permissions";

  private final offerService offerService;
  private final offerValidator offerValidator;
  private final offerRetrieveValidator offerRetrieveValidator;
  private final offerImageComparisonRequestValidator imageRequestValidator;
  private final offerHeaders offerHeaders;
  private final offerResponseValidator offerResponseValidator;
  private final offerMockService offerMockService;
  private final offerPermissionService offerPermissionService;
  private final offerHeaderValidator offerHeaderValidator;
  private final CustomerRoomUpgradeService customerRoomUpgradeService;
  private final CommEsbDao commEsbDao;

  @PostMapping(value = "/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiOperation(value = "", response = offerReservationResponse.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class)))}
  )
  public offerReservationResponse searchReservations(
      @RequestBody offerReservationRequest offerReservationRequest,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws IOException {
    offerHeaders offerHeadersBookings = new offerHeaders();
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeadersBookings.setxyzVirtualized(FALSE);
    } else {
      offerHeadersBookings.setxyzVirtualized(TRUE);
    }
    offerHeadersBookings.setApplicationId(xyzApplicationId);
    offerHeadersBookings.setChannelId(xyzChannelId);
    offerHeadersBookings.setTransactionId(xyzTransactionId);
    offerHeadersBookings.setUserId(xyzUser);
    offerHeadersBookings.setRequesterId(xyzRequestorId);
    offerHeadersBookings.setxyzPingToken(xyzPingToken);

    offerValidator.validate(offerReservationRequest, offerHeadersBookings);
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeadersBookings.getxyzPingToken() != null) {
      userPermissionsResult = offerPermissionService.getUserPermissions(
          offerHeadersBookings.getxyzPingToken());
    }
    offerReservationResponse response;
    if (StringUtils.equalsIgnoreCase(offerHeadersBookings.getxyzVirtualized(), TRUE)) {
      response = offerMockService.prepareResponse(xyzTransactionId);
    } else {
      try {
        response = offerService.search(offerReservationRequest, userPermissionsResult);
        if (response != null && response.getSearchCriteria() != null) {
          offerHeadersBookings.setPayLoad(response.getSearchCriteria());
        }
        if (response != null && userPermissionsResult != null && userPermissionsResult.getUserPermission() != null) {
          response.setUserPermission(userPermissionsResult.getUserPermission());
        }
        LoggingUtil.securityLogging(offerHeadersBookings, "/bookings", "POST",
            userPermissionsResult, offerConstants.SUCCESS, null);
      } catch (Exception e) {
        String searchCriteria = offerService.getSearchCriteria(offerReservationRequest);
        if (searchCriteria != null && !searchCriteria.isEmpty()) {
          offerHeadersBookings.setPayLoad(searchCriteria);
        }
        LoggingUtil.securityLogging(offerHeadersBookings, "/bookings", "POST",
            userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
        throw e;
      }
    }
    return response;
  }

  @GetMapping("/tapReservations")
  @ApiOperation(value = "tapReservations", response = ResponseEntity.class)
  public ResponseEntity<List<TapReservationResponse>> getTapReservations(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_LOYALTY_ID) final String loylatyId,
      @RequestHeader(value = ApiHeaders.xyz_LANGUAGE, required = false) final String xyzLanguage) {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzLanguage(xyzLanguage);

    return offerService.getTapReservations(startDate, endDate, loylatyId);
  }

  @GetMapping("/{confirmationNumber}/{confirmationDate}")
  @ApiOperation(value = "", response = offerReservationRetrieveResponse.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = offerReservationRetrieveResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public offerReservationRetrieveResponse retrieveReservations(

      @PathVariable(value = "confirmationNumber") final String confirmationNumber,
      @PathVariable(value = "confirmationDate") final String confirmationDate,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws IOException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerRetrieveValidator.validate(confirmationNumber, confirmationDate, StringUtils.EMPTY, StringUtils.EMPTY, offerHeaders);
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      userPermissionsResult = offerPermissionService.getUserPermissions(
          offerHeaders.getxyzPingToken());
    }
    offerReservationRetrieveResponse response;
    if (StringUtils.equalsIgnoreCase(offerHeaders.getxyzVirtualized(), TRUE)) {
      response = getResponse(offerHeaders, confirmationNumber, confirmationDate, "", "imageIdNill");
    } else {
      try {
        response = offerService.retrieveReservations(confirmationNumber, confirmationDate,
            StringUtils.EMPTY, userPermissionsResult);
        if (response != null && userPermissionsResult != null && userPermissionsResult.getUserPermission() != null) {
          response.setUserPermission(userPermissionsResult.getUserPermission());
        }
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
            + confirmationDate, "GET", userPermissionsResult, offerConstants.SUCCESS, null);
      } catch (Exception e) {
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
            + confirmationDate, "GET", userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
        throw e;
      }
    }
    return response;
  }

  @GetMapping("/{confirmationNumber}/{confirmationDate}/{imageId}")
  @ApiOperation(value = "", response = offerReservationRetrieveResponse.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = offerReservationRetrieveResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public offerReservationRetrieveResponse getReservationImage(
      @PathVariable(value = "confirmationNumber") final String confirmationNumber,
      @PathVariable(value = "confirmationDate") final String confirmationDate,
      @PathVariable(value = "imageId") final String imageId,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws IOException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }

    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      userPermissionsResult = offerPermissionService.getUserPermissions(
          offerHeaders.getxyzPingToken());
    }
    offerReservationRetrieveResponse response;
    if (StringUtils.equalsIgnoreCase(offerHeaders.getxyzVirtualized(), TRUE)) {
      response = getResponse(offerHeaders, confirmationNumber, confirmationDate, imageId, "imageId");
    } else {
      try {
        response = offerService.retrieveReservations(confirmationNumber, confirmationDate, imageId, userPermissionsResult);
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
            + confirmationDate + offerConstants.SLASH + imageId, "GET", userPermissionsResult, offerConstants.SUCCESS, null);
      } catch (Exception e) {
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
                + confirmationDate + offerConstants.SLASH + imageId, "GET", userPermissionsResult,
            offerConstants.ERROR_CODE, LoggingUtil.getError(e));
        throw e;
      }
    }
    return response;
  }

  @GetMapping("/{confirmationNumber}/{confirmationDate}/{imageId}/changelog")
  @ApiOperation(value = "", response = ChangeLog.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = ChangeLog.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public ChangeLog compareReservations(
      @PathVariable(value = "confirmationNumber") final String confirmationNumber,
      @PathVariable(value = "confirmationDate") final String confirmationDate,
      @PathVariable(value = "imageId") final String imageId,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws IOException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    imageRequestValidator.validate(offerHeaders, confirmationNumber, confirmationDate, imageId);
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      userPermissionsResult = offerPermissionService.getUserPermissions(
          offerHeaders.getxyzPingToken());
    }
    ChangeLog response;
    if (StringUtils.equalsIgnoreCase(offerHeaders.getxyzVirtualized(), TRUE)) {
      return offerMockService.compareReservations(confirmationNumber, confirmationDate, imageId, xyzTransactionId);
    } else {
      try {
        response = offerService.compareReservations(confirmationNumber, confirmationDate, imageId);
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
                + confirmationDate + offerConstants.SLASH + imageId + offerConstants.SLASH + "changelog", "GET",
            userPermissionsResult, offerConstants.SUCCESS, null);
      } catch (Exception e) {
        LoggingUtil.securityLogging(offerHeaders, offerConstants.SLASH + confirmationNumber + offerConstants.SLASH
                + confirmationDate + offerConstants.SLASH + imageId + offerConstants.SLASH + "changelog", "GET",
            userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
        throw e;
      }
      return response;
    }
  }

  @GetMapping("/potentialEnrollments")
  @ApiOperation(value = "", response = EnrollmentResponse.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = EnrollmentResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public EnrollmentResponse fetchPotentialEnrollments(
      @ApiParam(value = "Hotel Code", required = true, example = "LONHB")
      @QueryParam("hotelMnemonic") final String hotelMnemonic,
      @ApiParam(value = "Date", required = true, example = "2023-01-23")
      @QueryParam("date") final String date,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    EnrollmentResponse response;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(
          offerHeaders.getxyzPingToken());
    }
    try {
      response = offerService.fetchPotentialEnrollments(hotelMnemonic, date);
    } catch (Exception e) {
      throw e;
    }
    return response;
  }

  private offerReservationRetrieveResponse getResponse(offerHeaders offerHeaders, String confirmationNumber,
                                                     String confirmationDate, String imageId, String type) {

    offerRetrieveValidator.validate(confirmationNumber, confirmationDate, imageId, type, offerHeaders);
    if (StringUtils.contains(offerHeaders.getTransactionId(), "rrt")) {
      offerHeaders.setTransactionId("multiSegmentV3AQC10");
    }
    offerReservationRetrieveResponse offerResponse = offerMockService.retrieveReservations(offerHeaders.getTransactionId());
    offerResponseValidator.validateRetrieveResponse(offerResponse);
    return offerResponse;
  }

  @GetMapping(PATH_PERMISSIONS)
  @ApiOperation(value = "", response = RolePermissions.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermissions.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public RolePermissions fetchPermissions(
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerHeaderValidator.validate(offerHeaders);

    RolePermissions response;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(
          offerHeaders.getxyzPingToken());
    }
    try {
      response = offerPermissionService.getPermissions();
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS, "GET",
          userPermissionsResult, offerConstants.SUCCESS, null);
    } catch (Exception e) {
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS, "GET",
          userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
      throw e;
    }
    return response;
  }

  @PostMapping(value = PATH_PERMISSIONS, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiOperation(value = "", response = RolePermission.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class)))}
  )
  public offerRolePermissionResponse addPermissions(
      @RequestBody offerRolePermissionRequest offerRolePermissionRequest,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws HRPException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerValidator.validate(offerRolePermissionRequest, offerHeaders);
    offerRolePermissionResponse response;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(offerHeaders.getxyzPingToken());
    }
    try {
      response = offerPermissionService.addPermissions(offerRolePermissionRequest);
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS, "POST",
          userPermissionsResult, offerConstants.SUCCESS, null);
    } catch (Exception e) {
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS, "POST",
          userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
      throw e;
    }
    return response;
  }

  @PutMapping(value = "/permissions/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiOperation(value = "To update the roles and permission", response = RolePermission.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class)))}
  )
  public offerRolePermissionResponse updatePermissions(
      @PathVariable(value = "id") final String id,
      @RequestBody offerRolePermissionRequest offerRolePermissionRequest,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) throws HRPException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerValidator.validate(offerRolePermissionRequest, offerHeaders);
    offerRolePermissionResponse response;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(offerHeaders.getxyzPingToken());
    }
    try {
      response = offerPermissionService.updatePermissions(offerRolePermissionRequest, id);
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "PUT",
          userPermissionsResult, offerConstants.SUCCESS, null);
    } catch (Exception e) {
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "PUT",
          userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
      throw e;
    }
    return response;
  }

  @DeleteMapping(value = "/permissions/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiOperation(value = "To update the roles and permission")
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(mediaType = "application/json")),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = offerErrorResponse.class)))}
  )
  public ResponseEntity<String> deletePermissions(
      @PathVariable(value = "id") final String id,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken

  ) throws HRPException {
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerHeaderValidator.validate(offerHeaders);
    String response;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(offerHeaders.getxyzPingToken());
    }
    try {
      response = offerPermissionService.deletePermissions(id);
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "DELETE", userPermissionsResult,
          offerConstants.SUCCESS, null);
    } catch (Exception e) {
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "DELETE",
          userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
      throw e;
    }
    return new ResponseEntity<>(response, HttpStatus.OK);
  }

  @GetMapping("/permissions/{id}")
  @ApiOperation(value = "", response = RolePermission.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermission.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public offerRolePermissionResponse retrievePermissions(
      @PathVariable(value = "id") final String id,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken
  ) {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);

    offerHeaderValidator.validate(offerHeaders);
    offerRolePermissionResponse response;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(offerHeaders.getxyzPingToken());
    }
    try {
      response = offerPermissionService.getPermissionsForRole(id);
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "GET",
          userPermissionsResult, offerConstants.SUCCESS, null);
    } catch (Exception e) {
      LoggingUtil.securityLogging(offerHeaders, PATH_PERMISSIONS + offerConstants.SLASH + id, "GET",
          userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
      throw e;
    }
    return response;
  }

  @GetMapping("/userPermissions")
  @ApiOperation(value = "", response = UserPermissionsResult.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermission.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public UserPermissionsResult getPermissions(
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_USER_ROLE, required = false) final String xyzUserRole)
      throws IOException {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);
    offerHeaders.setxyzUserRole(xyzUserRole);
    //check to return a fake response
    if (StringUtils.isBlank(xyzVirtualized)) {
      offerHeaders.setxyzVirtualized(FALSE);
    } else {
      offerHeaders.setxyzVirtualized(TRUE);
    }
    List<Error> validationErrorList = offerHeaderValidator.validate(offerHeaders);
    validationErrorList = offerHeaderValidator.validatePingToken(offerHeaders, validationErrorList);
    if (!validationErrorList.isEmpty()) {
      throw new ValidationException(validationErrorList);
    }

    if (StringUtils.equalsIgnoreCase(offerHeaders.getxyzVirtualized(), TRUE)) {
      Object response = offerMockService.getUserPermissions(xyzPingToken, offerHeaders);
      if (response instanceof UserPermissionsResult) {
        UserPermissionsResult userPermissionsResult = (UserPermissionsResult) response;
        return userPermissionsResult;
      } else {
        throw new ValidationException((List<Error>) response);
      }
    } else {
      try {
        UserPermissionsResult userPermissionsResult = offerPermissionService.getUserPermissions(xyzPingToken);
        LoggingUtil.securityLogging(offerHeaders, "/userPermissions", "GET",
            userPermissionsResult, offerConstants.SUCCESS, null);
        return userPermissionsResult;
      } catch (Exception e) {
        UserPermissionsResult userPermissionsResult = offerPermissionService.getUserPermissions(xyzPingToken);
        LoggingUtil.securityLogging(offerHeaders, "/userPermissions", "GET",
            userPermissionsResult, offerConstants.ERROR_CODE, LoggingUtil.getError(e));
        throw e;
      }
    }
  }

  @GetMapping("/customerRoomUpgrade")
  @ApiOperation(value = "customerRoomUpgrade", response = CustomerRoomUpgradeResponse.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermission.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "405", description = "Method Not Allowed",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "407", description = "Proxy authentication required",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "429", description = "Too many requests",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "500", description = "Internal Server Error",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public CustomerRoomUpgradeResponse customerRoomUpgrade(
      @ApiParam(value = "Event type")
      @QueryParam(offerConstants.EVENT_TYPE) final String eventType,
      @ApiParam(value = "Confirmation number")
      @QueryParam(offerConstants.CONFIRMATION_NBR) final String confirmationNumber,
      @ApiParam(value = "Confirmation date")
      @QueryParam(offerConstants.CONFIRMATION_DATE) final String confirmationDate,
      @ApiParam(value = "Membership number")
      @QueryParam(offerConstants.MEMBERSHIP_NBR) final String membershipNumber,
      @ApiParam(value = "Hotel Code")

      @QueryParam(offerConstants.HOTEL_CODE) final String hotelMnemonic,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_USER_ROLE, required = false) final String xyzUserRole,
      @RequestHeader(value = ApiHeaders.xyz_LANGUAGE, required = false) final String xyzLanguage)
      throws IOException {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);
    offerHeaders.setxyzLanguage(xyzLanguage);

    List<Error> validationErrorList = offerHeaderValidator.validate(offerHeaders);
    validationErrorList = offerHeaderValidator.validatePingToken(offerHeaders, validationErrorList);
    if (!validationErrorList.isEmpty()) {
      throw new ValidationException(validationErrorList);
    }
    CustomerRoomUpgradeResponse customerRoomUpgradeResponse;
    UserPermissionsResult userPermissionsResult = null;
    if (offerHeaders.getxyzPingToken() != null) {
      offerPermissionService.getUserPermissions(offerHeaders.getxyzPingToken());
    }
    QueryParams queryParams = QueryParams.builder()
        .eventType(eventType)
        .confirmationNumber(confirmationNumber)
        .confirmationDate(confirmationDate)
        .membershipNumber(membershipNumber)
        .hotelMnemonic(hotelMnemonic)
        .build();
    RequestMetadata metadata = RequestMetadata.builder()
        .offerHeaders(offerHeaders)
        .queryParams(queryParams)
        .build();

    if (StringUtils.equalsIgnoreCase(offerHeaders.getxyzVirtualized(), TRUE)) {
      Object response = offerMockService.lookupCRU(xyzPingToken, metadata);
      if (response instanceof CustomerRoomUpgradeResponse) {
        return (CustomerRoomUpgradeResponse) response;
      } else {
        throw new ValidationException((List<Error>) response);
      }
    } else {
      customerRoomUpgradeResponse = customerRoomUpgradeService.loadContact(metadata);
      LoggingUtil.securityLogging(offerHeaders, "/customerRoomUpgrade", "GET",
          userPermissionsResult, offerConstants.SUCCESS, null);
      if (customerRoomUpgradeResponse instanceof CustomerRoomUpgradeResponse) {
        return customerRoomUpgradeResponse;
      } else {
        LoggingUtil.securityLogging(offerHeaders, "/customerRoomUpgrade", "GET",
            userPermissionsResult, offerConstants.ERROR_CODE,
            LoggingUtil.getError(new ValidationException((List<Error>) customerRoomUpgradeResponse)));
        throw new ValidationException((List<Error>) customerRoomUpgradeResponse);
      }
    }
  }

  @PostMapping("/communications/notifications")
  @ApiOperation(value = "communicationNotification", response = ResponseEntity.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermission.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public ResponseEntity communicationNotification(
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_USER_ROLE, required = false) final String xyzUserRole,
      @RequestHeader(value = ApiHeaders.xyz_LANGUAGE, required = false) final String xyzLanguage,
      @RequestBody CommNotificationRequest commNotificationRequest)
      throws IOException {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);
    offerHeaders.setxyzLanguage(xyzLanguage);

    RequestMetadata requestMetadata = RequestMetadata.builder()
        .offerHeaders(offerHeaders)
        .build();

    return commEsbDao.sendMemberNotification(requestMetadata, commNotificationRequest);
  }

  @PostMapping("/roomUpgrades")
  @ApiOperation(value = "roomUpgrade", response = ResponseEntity.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = RolePermission.class))),
      @ApiResponse(responseCode = "400", description = "Bad Request",
          content = @Content(schema = @Schema(implementation = Errors.class))),
      @ApiResponse(responseCode = "404", description = "Not Found",
          content = @Content(schema = @Schema(implementation = Errors.class)))})
  public ResponseEntity roomUpgrades(
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId,
      @RequestHeader(value = ApiHeaders.X_xyz_PING_TOKEN, required = false) final String xyzPingToken,
      @RequestHeader(value = ApiHeaders.xyz_VIRTUALIZED, required = false) final String xyzVirtualized,
      @RequestHeader(value = ApiHeaders.X_xyz_USER_ROLE, required = false) final String xyzUserRole,
      @RequestHeader(value = ApiHeaders.xyz_LANGUAGE, required = false) final String xyzLanguage,
      @RequestBody RoomUpgrade roomUpgrade)
      throws IOException {
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerHeaders.setxyzPingToken(xyzPingToken);
    offerHeaders.setxyzLanguage(xyzLanguage);

    RequestMetadata requestMetadata = RequestMetadata.builder()
        .offerHeaders(offerHeaders)
        .build();

    return commEsbDao.sendRoomUpdate(requestMetadata, roomUpgrade);
  }
}