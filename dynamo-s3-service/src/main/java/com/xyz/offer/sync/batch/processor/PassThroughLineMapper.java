package com.xyz.offer.sync.batch.processor;

import org.springframework.batch.item.file.LineMapper;

public class PassThroughLineMapper implements LineMapper<String> {

  @Override
  public String mapLine(String line, int lineNumber) throws Exception {
    return line;
  }
}
