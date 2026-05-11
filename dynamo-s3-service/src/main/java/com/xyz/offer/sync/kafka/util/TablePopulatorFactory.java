package com.xyz.offer.sync.kafka.util;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.kafka.common.DynamoTable;
import com.xyz.offer.sync.kafka.service.TablePopulator;

@Component
public class TablePopulatorFactory {

  private Map<DynamoTable, TablePopulator> tablePopulatorMap;

  @Autowired
  public TablePopulatorFactory(List<TablePopulator> tablePopulators) {
    tablePopulatorMap = tablePopulators.stream()
        .collect(Collectors.toUnmodifiableMap(TablePopulator::getDynamoTable, Function.identity()));
  }

  public TablePopulator getTablePopulator(DynamoTable dynamoTableName) {
    return Optional.ofNullable(tablePopulatorMap.get(dynamoTableName)).orElseThrow(IllegalArgumentException::new);
  }
}
