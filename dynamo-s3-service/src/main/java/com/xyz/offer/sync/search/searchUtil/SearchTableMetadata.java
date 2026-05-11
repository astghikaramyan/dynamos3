package com.xyz.offer.sync.search.searchUtil;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import com.xyz.offer.sync.search.model.Cardinality;

import lombok.Data;

@Data
public class SearchTableMetadata {
  final Cardinality cardinality;
  final String table;
  final List<String> pkFields;
  final BitSet pkBitSet;
  final List<String> skFields;
  final List<BitSet> skBitSets;

  public SearchTableMetadata(Cardinality cardinality, String table, List<String> pkFields, List<String> skFields) {
    this.cardinality = cardinality;
    this.table = table;
    this.pkFields = pkFields;
    this.pkBitSet = BitSetUtils.bitSetFromFields(pkFields);
    this.skFields = skFields;
    this.skBitSets = buildSearchKeyBitsets(skFields);
  }

  private List<BitSet> buildSearchKeyBitsets(List<String> skFields) {
    List<BitSet> result = new ArrayList<>();
    List<String> searchFields = new ArrayList<>();
    for (String field : skFields) {
      searchFields.add(field);
      BitSet searchBitSet = BitSetUtils.bitSetFromFields(searchFields);
      result.add(searchBitSet);
    }
    return result;
  }

  public boolean pkMatches(BitSet fields) {
    BitSet result = (BitSet) pkBitSet.clone();
    result.and(fields);
    return pkBitSet.equals(result);
  }
}
