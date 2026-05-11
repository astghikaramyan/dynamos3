package com.xyz.offer.sync.search.searchUtil;

import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

import lombok.Getter;

@Getter
public class QueryPlan {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(QueryPlan.class);

  private final BitSet searchBitSet;
  private final long searchBitSetKey;
  private final String searchFields;
  private final ExecutionPlan executionPlan;

  public QueryPlan(BitSet searchBitSet, long searchBitSetKey, String searchFields,
                   List<SearchTableMetadata> possibleSearchTables) {
    this.searchBitSet = searchBitSet;
    this.searchBitSetKey = searchBitSetKey;
    this.searchFields = searchFields;
    List<ExecutionPlan> scoredTables = possibleSearchTables
        .stream()
        .map(x -> {
          return new ExecutionPlan(this.searchBitSet, x);
        })
        .collect(Collectors.toList());
    this.executionPlan = scoredTables
        .stream()
        .max(Comparator.comparing(ExecutionPlan::getScore))
        .orElse(null);
    if (false) {
      LOGGER.info("\n\nFor QueryPlan {}", this);
      Optional<ExecutionPlan> plan = Optional.ofNullable(executionPlan);
      LOGGER.info("highest score plan: {}", (plan.<Object>map(value -> value.getSearchTable().getTable()).orElse(null)));
      scoredTables
          .forEach(x -> LOGGER.info("Score for table {}: {}", x.getSearchTable().getTable(), x.getScore()));
    }
  }

  @Override
  public String toString() {
    return "QueryPlan{"
        + "searchBitSet=" + getSearchBitSet()
        + ", searchBitSetKey=" + getSearchBitSetKey()
        + ", searchFields='" + getSearchFields() + '\''
        + ", executionPlan=" + getExecutionPlan()
        + '}';
  }
}
