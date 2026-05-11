package com.xyz.offer.sync.kafka.exception;

public class MessageProcessException extends RuntimeException {
  
  public MessageProcessException(String message) {
    super(message);
  }

  public MessageProcessException(String message, Throwable cause) {
    super(message, cause);
  }
}
