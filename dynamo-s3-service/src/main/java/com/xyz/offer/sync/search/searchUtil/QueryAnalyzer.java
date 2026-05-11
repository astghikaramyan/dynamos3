package com.xyz.offer.sync.search.searchUtil;

import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;

import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.SearchFormFields;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;

public class QueryAnalyzer {
  private static final Logger LOGGER = xyzLoggerFactory.getLogger(QueryAnalyzer.class);

  private static QueryAnalyzer INSTANCE;
  private final List<List<String>> allSearchCombinations; // list of all possible form combinations
  private final Map<Long, QueryPlan> queryPlans = new TreeMap<>();
  SearchDatabaseMetadata metadata = SearchDatabaseMetadata.getInstance();

  private QueryAnalyzer() {
    allSearchCombinations = SearchFormFieldCombinationBuilder.buildCombinations(SearchFormFields.stringValues());
    allSearchCombinations.stream().forEach(this::buildQueryPlanForSearchCase);
  }

  private void buildQueryPlanForSearchCase(List<String> searchFields) {
    BitSet searchFieldBitSet = BitSetUtils.bitSetFromFields(searchFields);
    long searchFieldBitSetKey = BitSetUtils.bitSetToLong(searchFieldBitSet);
    List<SearchTableMetadata> possibleSearchTables = metadata.findTablesByPk(searchFieldBitSet);
    queryPlans.put(searchFieldBitSetKey, new QueryPlan(searchFieldBitSet, searchFieldBitSetKey,
        searchFields.toString(), possibleSearchTables));
  }

  public QueryPlan getQueryPlan(offerReservationRequest rq) {
    BitSet requestBitSet = BitSetUtils.bitSetFromFields(rq);
    return queryPlans.get(BitSetUtils.bitSetToLong(requestBitSet));
  }

  public ExecutionPlan getExecutionPlan(offerReservationRequest rq) {
    BitSet requestBitSet = BitSetUtils.bitSetFromFields(rq);
    return queryPlans.get(BitSetUtils.bitSetToLong(requestBitSet)).getExecutionPlan();
  }

  public void reportQueryPlans() {
    for (Map.Entry<Long, QueryPlan> entry : queryPlans.entrySet()) {
      LOGGER.info(entry.getValue().toString());
    }
  }

  public static synchronized QueryAnalyzer getInstance() {
    if (INSTANCE == null) {
      INSTANCE = new QueryAnalyzer();
    }
    return INSTANCE;
  }

  public void reportNoExecutionPlans() {
    queryPlans.values()
        .stream()
        .filter(x -> x.getExecutionPlan() == null)
        .forEach(x -> LOGGER.info(x.toString()));
  }
}
