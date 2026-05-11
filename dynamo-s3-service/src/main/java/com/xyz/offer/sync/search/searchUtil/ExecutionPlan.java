package com.xyz.offer.sync.search.searchUtil;

import java.util.BitSet;

import lombok.Data;

@Data
public class ExecutionPlan {
  private final SearchTableMetadata searchTable;
  private final BitSet pkBits;
  private final BitSet skBits;
  private final BitSet predicateBits;
  private final int score;

  public ExecutionPlan(BitSet searchBitSet, SearchTableMetadata searchTable) {
    this.searchTable = searchTable;
    this.pkBits = searchTable.getPkBitSet();
    BitSet remainingBitsToMatch = subtractOutPKBitSet(searchBitSet);
    this.skBits = calculateLargestMatchedSortKeyBits(remainingBitsToMatch);
    this.predicateBits = subtractOutSortKeyBitSet(remainingBitsToMatch, skBits);
    this.score = calculateScore();
  }

  private BitSet subtractOutPKBitSet(BitSet searchBitSet) {
    BitSet remainingBitsToMatch = (BitSet) searchBitSet.clone();
    remainingBitsToMatch.xor(searchTable.pkBitSet);
    return remainingBitsToMatch;
  }

  private BitSet calculateLargestMatchedSortKeyBits(BitSet remainingBitsToMatch) {
    BitSet match = new BitSet();
    for (BitSet skSegment : searchTable.skBitSets) {
      BitSet test = (BitSet) skSegment.clone();
      test.and(remainingBitsToMatch);
      if (test.equals(skSegment)) {
        match = test;
      } else {
        break;
      }
    }
    return match;
  }

  private BitSet subtractOutSortKeyBitSet(BitSet remainingBitsToMatch, BitSet matchedSortKeyBits) {
    BitSet result = (BitSet) remainingBitsToMatch.clone();
    result.xor(matchedSortKeyBits);
    return result;
  }

  private int calculateScore() {
    int score = 0;
    switch (searchTable.getCardinality()) {
      case MED: {
        score += 2;
        break;
      }
      case HIGH: {
        score += 3;
        break;
      }
      case MAX: {
        score += 5;
        break;
      }
      default: {
        break;
      }
    }
    score += skBits.cardinality();
    score += pkBits.cardinality();
    return score;
  }
}
