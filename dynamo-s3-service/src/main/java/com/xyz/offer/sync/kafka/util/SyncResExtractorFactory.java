package com.xyz.offer.sync.kafka.util;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.common.SyncResVersion;
import com.xyz.offer.sync.kafka.service.SyncResExtractor;

@Component
public class SyncResExtractorFactory {

  private Map<SyncResVersion, SyncResExtractor> versionMap;

  @Autowired
  public SyncResExtractorFactory(List<SyncResExtractor> syncResExtractors) {
    versionMap = syncResExtractors.stream()
        .collect(Collectors.toUnmodifiableMap(SyncResExtractor::getSyncResVersion, Function.identity()));
  }

  public SyncResExtractor getSyncResExtractor(SyncResVersion versionType) {
    return Optional.ofNullable(versionMap.get(versionType)).orElseThrow(IllegalArgumentException::new);
  }
}
