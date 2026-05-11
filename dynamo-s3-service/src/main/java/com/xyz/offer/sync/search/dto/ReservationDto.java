package com.xyz.offer.sync.search.dto;

import java.util.List;
import java.util.Map;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;

import lombok.Data;

@Data
public class ReservationDto {

  private int totalResults;
  private List<Map<String, AttributeValue>> mapList;
}
