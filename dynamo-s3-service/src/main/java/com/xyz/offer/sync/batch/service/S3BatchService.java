package com.xyz.offer.sync.batch.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.xyz.offer.sync.search.constant.offerConstants;

@Service
public class S3BatchService {
  private static final Logger LOGGER = LoggerFactory.getLogger(S3BatchService.class);
  public static final String BUCKET = "Bucket: {}";
  public static final String CLOSING_THE_RESOURCES = "Closing the resources ";
  public static final String EXCEPTION_WHILE_CLOSING_THE_RESOURCES = "Exception while closing the resources: {}";

  private final AmazonS3 s3BatchClient;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  @Autowired
  public S3BatchService(AmazonS3 s3BatchClient, @Value("${amazon.aws.s3.bucketName}") String outboundBucket) {
    this.s3BatchClient = s3BatchClient;
    this.outboundBucket = outboundBucket;
  }

  public PutObjectResult put(String confirmationNumber, String createdDate, int imageId, String compressedMessage) {

    LOGGER.debug(BUCKET, outboundBucket);
    String key = confirmationNumber + offerConstants.UNDER_SCORE + createdDate + offerConstants.UNDER_SCORE + imageId;
    ObjectMetadata metadata = null;
    ByteArrayInputStream byteArrayInputStream = null;
    byte[] bytes = null;
    try {
      bytes = compressedMessage.getBytes();
      metadata = new ObjectMetadata();
      metadata.setContentLength(bytes.length);
      byteArrayInputStream = new ByteArrayInputStream(bytes);
      PutObjectRequest putObjectRequest = new PutObjectRequest(outboundBucket, offerConstants.offer_SYNC
          + '/' + createdDate + '/' + confirmationNumber + offerConstants.UNDER_SCORE
          + createdDate + '/' + key, byteArrayInputStream, metadata);
      return s3BatchClient.putObject(putObjectRequest);
    } finally {
      LOGGER.debug(CLOSING_THE_RESOURCES);
      if (byteArrayInputStream != null) {
        try {
          byteArrayInputStream.close();
        } catch (IOException e) {
          LOGGER.error(EXCEPTION_WHILE_CLOSING_THE_RESOURCES, ExceptionUtils.getStackTrace(e));
        } catch (Exception e) {
          LOGGER.error(EXCEPTION_WHILE_CLOSING_THE_RESOURCES, ExceptionUtils.getStackTrace(e));
        }
      }
    }
  }

  public PutObjectResult putPartFiles(byte[] bytes, String key) {

    LOGGER.debug(BUCKET, outboundBucket);
    ObjectMetadata metadata = null;
    ByteArrayInputStream byteArrayInputStream = null;
    try {
      metadata = new ObjectMetadata();
      metadata.setContentLength(bytes.length);
      byteArrayInputStream = new ByteArrayInputStream(bytes);
      PutObjectRequest putObjectRequest = new PutObjectRequest(outboundBucket, key, byteArrayInputStream, metadata);
      LOGGER.debug("PutObjectRequest , {}", putObjectRequest);
      return s3BatchClient.putObject(putObjectRequest);
    } finally {
      LOGGER.debug(CLOSING_THE_RESOURCES);
      if (byteArrayInputStream != null) {
        try {
          byteArrayInputStream.close();
        } catch (IOException e) {
          LOGGER.error(EXCEPTION_WHILE_CLOSING_THE_RESOURCES, ExceptionUtils.getStackTrace(e));
        } catch (Exception e) {
          LOGGER.error(EXCEPTION_WHILE_CLOSING_THE_RESOURCES, ExceptionUtils.getStackTrace(e));
        }
      }
    }
  }
}
