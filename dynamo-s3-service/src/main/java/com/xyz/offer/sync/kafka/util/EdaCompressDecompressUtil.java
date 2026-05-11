package com.xyz.offer.sync.kafka.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;

@Component
public class EdaCompressDecompressUtil {

  private static final Logger LOGGER = LoggerFactory.getLogger(EdaCompressDecompressUtil.class);

  private ObjectMapper mapper;

  @Autowired
  public EdaCompressDecompressUtil(@Qualifier("offerObjectMapper") ObjectMapper mapper) {
    this.mapper = mapper;

  }

  public String compress(EdaMessage edaMessage) {

    byte[] encodedMessage = null;
    ByteArrayOutputStream byteArrayOutputStream = null;
    GZIPOutputStream gzip = null;

    try {
      String payload = mapper.writeValueAsString(edaMessage);
      byteArrayOutputStream = new ByteArrayOutputStream(payload.toString().length() / 10);
      gzip = new GZIPOutputStream(byteArrayOutputStream);
      gzip.write(payload.toString().getBytes(StandardCharsets.UTF_8));
      gzip.close();
      encodedMessage = Base64.getEncoder().encode(byteArrayOutputStream.toByteArray());
      LOGGER.debug("Compressed EDA message {}", new String(encodedMessage));
      return new String(encodedMessage);
    } catch (Exception e) {
      LOGGER.error("Exception occured while compressing {}", ExceptionUtils.getStackTrace(e));
    } finally {
      try {
        if (null != byteArrayOutputStream) {
          byteArrayOutputStream.close();
        }
      } catch (IOException e) {
        LOGGER.error("Exception while closing the resource {}", ExceptionUtils.getStackTrace(e));
      }
    }
    return null;
  }

}
