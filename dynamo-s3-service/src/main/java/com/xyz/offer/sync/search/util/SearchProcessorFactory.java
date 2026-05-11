package com.xyz.offer.sync.search.util;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.common.ReservationEnum;
import com.xyz.offer.sync.search.service.Processor;

@Component
public class SearchProcessorFactory {

  private Map<ReservationEnum, Processor> versionMap;

  @Autowired
  public SearchProcessorFactory(List<Processor> processors) {
    versionMap = processors.stream().collect(Collectors.toMap(Processor::getType, Function.identity()));
  }

  public Processor getVersion(ReservationEnum versionType) {
    return Optional.ofNullable(versionMap.get(versionType)).orElseThrow(IllegalArgumentException::new);
  }

}
