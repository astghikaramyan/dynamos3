package com.xyz.offer.sync.batch.controller;

import org.slf4j.Logger;
import org.springframework.batch.core.BatchStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xyz.enterprise.reservation.model.v3.xyz.response.Errors;
import com.xyz.offer.sync.batch.service.offerBatchService;
import com.xyz.offer.sync.batch.validator.offerImportBatchesValidator;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.request.offerHeaders;
import com.xyz.offer.sync.search.searchConstants.ApiHeaders;

import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/")
public class BatchController {
  private offerBatchService offerBatchService;
  private offerHeaders offerHeaders;
  private offerImportBatchesValidator offerImportBatchesValidator;

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(BatchController.class);

  @Autowired
  public BatchController(offerBatchService offerBatchService,
                         offerHeaders offerHeaders,
                         offerImportBatchesValidator offerImportBatchesValidator) {
    this.offerBatchService = offerBatchService;
    this.offerImportBatchesValidator = offerImportBatchesValidator;
    this.offerHeaders = offerHeaders;
  }

  @GetMapping("/batches")
  @ApiOperation(value = "", response = BatchStatus.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = BatchStatus.class))),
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
  public BatchStatus importBatches(

      @RequestParam(value = "fromDate", required = true) final String fromDate,
      @RequestParam(value = "toDate", required = true) final String toDate,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId
  ) throws Exception {

    LOGGER.debug("Spring batch started with parameters fromDate {} and toDate{} ", fromDate, toDate);
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);
    offerImportBatchesValidator.validate(fromDate, toDate, offerHeaders);

    return offerBatchService.processBatches(fromDate, toDate);
  }

  @GetMapping("/executeJob")
  @ApiOperation(value = "", response = BatchStatus.class)
  @Operation(responses = {@ApiResponse(responseCode = "200", description = "Successful response",
      content = @Content(schema = @Schema(implementation = BatchStatus.class))),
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
  public BatchStatus executeJob(

      @RequestParam(value = "fileName", required = true) final String fileName,
      @RequestParam(value = "key", required = true) final String key,
      @RequestHeader(value = ApiHeaders.xyz_APPLICATION_ID, required = false) final String xyzApplicationId,
      @RequestHeader(value = ApiHeaders.xyz_CHANNEL_ID, required = false) final String xyzChannelId,
      @RequestHeader(value = ApiHeaders.xyz_REQUESTOR_ID, required = false) final String xyzRequestorId,
      @RequestHeader(value = ApiHeaders.xyz_USER_ID, required = false) final String xyzUser,
      @RequestHeader(value = ApiHeaders.xyz_TX_ID, required = false) final String xyzTransactionId
  ) throws Exception {

    LOGGER.debug("Spring job execution with jobParameters fileName {} and key{} ", fileName, key);
    offerHeaders.setApplicationId(xyzApplicationId);
    offerHeaders.setChannelId(xyzChannelId);
    offerHeaders.setTransactionId(xyzTransactionId);
    offerHeaders.setUserId(xyzUser);
    offerHeaders.setRequesterId(xyzRequestorId);

    LOGGER.debug("executeJob controller fileName {} and key {} ", fileName, key);
    return offerBatchService.executeJob(fileName, key);
  }
}
