package com.xyz.offer.sync.search.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.google.gson.Gson;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.offerHotelReservation;

@Component
@Profile("!dev")
public class S3CommonUtil {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(S3CommonUtil.class);

  @Autowired
  private final AmazonS3 s3Client;

  @Autowired
  private DecompressEDAUtil decompressEDAUtil;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  @Autowired
  public S3CommonUtil(AmazonS3 s3Client, @Value("${amazon.aws.s3.bucketName}") String outboundBucket,
                      DecompressEDAUtil decompressEDAUtil) {
    this.s3Client = s3Client;
    this.outboundBucket = outboundBucket;
    this.decompressEDAUtil = decompressEDAUtil;
  }

  public String getRawDataFromS3(offerHotelReservation offerHotelReservation) {

    EdaMessage edaMessage = null;
    InputStream objectData = null;
    BufferedReader streamReader = null;
    String key = null;
    if (offerHotelReservation.getConfirmationNumber() != null
        && offerHotelReservation.getConfirmationDate() != null
        && offerHotelReservation.getImageId() != null) {
      key = offerHotelReservation.getConfirmationNumber() + "_"
          + offerHotelReservation.getConfirmationDate() + "_"
          + offerHotelReservation.getImageId();
    } else {
      LOGGER.info("Key is not present for the reservation");
      return offerConstants.KEY_NOT_FOUND;
    }
    try {
      S3Object object = s3Client.getObject(outboundBucket, offerConstants.offer_SYNC + '/'
          + offerHotelReservation.getConfirmationDate() + '/' + offerHotelReservation.getConfirmationNumber()
          + offerConstants.UNDER_SCORE + offerHotelReservation.getConfirmationDate() + '/' + key);
      objectData = object.getObjectContent();
      String compressedEDA = StreamUtils.copyToString(objectData, StandardCharsets.UTF_8);
      try {
        String jsonObject = new JSONObject(decompressEDAUtil.decompressEDAMessage(compressedEDA)).toString();
        Gson gson = new Gson();
        edaMessage = gson.fromJson(jsonObject, EdaMessage.class);
      } catch (JSONException jsonException) {
        throw new JSONException(jsonException);
      }
      if (edaMessage != null && edaMessage.getMessage() != null) {
        return edaMessage.getMessage();
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching data from S3 {} ", ExceptionUtils.getStackTrace(e));
      if (e.toString().contains("Error Code: NoSuchKey")) {
        return offerConstants.KEY_NOT_FOUND;
      } else {
        return offerConstants.ERROR_CONNECTION;
      }
    } finally {
      try {
        if (null != objectData) {
          objectData.close();
        }
        if (null != streamReader) {
          streamReader.close();
        }
      } catch (IOException e) {
        LOGGER.error("Exception while closing resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return null;
  }

  public EdaMessage getEDAMessage(offerHotelReservation offerHotelReservation) {

    EdaMessage edaMessage = null;
    InputStream objectData = null;
    BufferedReader streamReader = null;
    String key = null;
    if (offerHotelReservation.getConfirmationNumber() != null
        && offerHotelReservation.getConfirmationDate() != null
        && offerHotelReservation.getImageId() != null) {
      key = offerHotelReservation.getConfirmationNumber() + "_"
          + offerHotelReservation.getConfirmationDate() + "_"
          + offerHotelReservation.getImageId();
    } else {
      LOGGER.info("Key is not present for the reservation");
      return null;
    }
    try {
      S3Object object = s3Client.getObject(outboundBucket, offerConstants.offer_SYNC + '/'
          + offerHotelReservation.getConfirmationDate() + '/' + offerHotelReservation.getConfirmationNumber()
          + offerConstants.UNDER_SCORE + offerHotelReservation.getConfirmationDate() + '/' + key);
      objectData = object.getObjectContent();
      streamReader = new BufferedReader(new InputStreamReader(objectData, "UTF-8"));
      StringBuilder responseStrBuilder = new StringBuilder();
      String inputStr;
      while ((inputStr = streamReader.readLine()) != null) {
        responseStrBuilder.append(inputStr);
      }
      try {
        String jsonObject = new JSONObject(decompressEDAUtil.decompressEDAMessage(responseStrBuilder.toString()))
            .toString();
        Gson gson = new Gson();
        edaMessage = gson.fromJson(jsonObject, EdaMessage.class);
      } catch (JSONException jsonException) {
        throw new JSONException(jsonException);
      }
      if (null != edaMessage) {
        return edaMessage;
      }
    } catch (Exception e) {
      LOGGER.error("Exception while fetching data from S3 {} ", ExceptionUtils.getStackTrace(e));
    } finally {
      try {
        if (null != objectData || null != streamReader) {
          objectData.close();
          streamReader.close();
        }
      } catch (IOException e) {
        LOGGER.error("Exception while closing resources {} ", ExceptionUtils.getStackTrace(e));
      }
    }
    return null;
  }
}
