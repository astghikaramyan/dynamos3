package com.xyz.offer.sync.search.searchUtil;

import java.util.ArrayList;
import java.util.List;

public class SearchFormFieldCombinationBuilder {

  public static List<List<String>> buildCombinations(List<String> choices) {
    return powerSet(choices);
  }

  static List<List<String>> powerSet(List<String> sequence) {
    List<List<String>> results = new ArrayList<>();
    powerSetInternal(sequence, results, new ArrayList<>(), 0);
    return results;
  }

  static void powerSetInternal(
      List<String> set, List<List<String>> powerSet, List<String> accumulator, int index) {
    if (index == set.size()) {
      powerSet.add(new ArrayList<>(accumulator));
    } else {
      accumulator.add(set.get(index));

      powerSetInternal(set, powerSet, accumulator, index + 1);
      accumulator.remove(accumulator.size() - 1);
      powerSetInternal(set, powerSet, accumulator, index + 1);
    }
  }
}
