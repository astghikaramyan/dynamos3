package com.xyz.offer.sync.search.util;

import java.util.Map;

import lombok.Data;

@Data
public class offerSearchDto {

  private String table;
  Map<String, String> pkFieldMap;
  Map<String, String> skFieldMap;
  Map<String, String> predicateFieldMap;
}
