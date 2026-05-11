package com.xyz.offer.sync.kafka.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.xyz.offer.sync.search.constant.offerConstants;

@Service
@Profile("!dev")
public class S3Service {
  private static final Logger LOGGER = LoggerFactory.getLogger(S3Service.class);
  public static final String EXCEPTION_WHILE_CLOSING_THE_RESOURCES = "Exception while closing the resources {}";

  private final AmazonS3 s3Client;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  @Autowired
  public S3Service(AmazonS3 s3Client, @Value("${amazon.aws.s3.bucketName}") String outboundBucket) {
    this.s3Client = s3Client;
    this.outboundBucket = outboundBucket;
  }

  public PutObjectResult put(String confirmationNumber, String createdDate, int imageId, String compressedMessage) {
    LOGGER.debug("Bucket: {}", outboundBucket);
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
      return s3Client.putObject(putObjectRequest);
    } finally {
      LOGGER.debug("Closing the resources ");
      if (byteArrayInputStream != null) {
        try {
          byteArrayInputStream.close();
        } catch (Exception e) {
          LOGGER.error(EXCEPTION_WHILE_CLOSING_THE_RESOURCES, ExceptionUtils.getStackTrace(e));
        }
      }
    }
  }

  public InputStream getFile(String fileName) {
    LOGGER.debug("Reading file from  S3 bucket: {}", fileName);
    LOGGER.debug("Bucket Name: {}", outboundBucket);
    try {
      S3Object object = s3Client.getObject(outboundBucket, fileName);
      return object.getObjectContent();
    } catch (Exception e) {
      LOGGER.error("Exception while reading the file from S3 {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }
}
