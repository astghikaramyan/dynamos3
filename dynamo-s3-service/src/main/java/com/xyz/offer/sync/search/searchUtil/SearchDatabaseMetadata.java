package com.xyz.offer.sync.search.searchUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.stream.Collectors;

import com.xyz.offer.sync.search.model.Cardinality;
import com.xyz.offer.sync.search.model.SearchFormFields;

class SearchDatabaseMetadata {
  List<SearchTableMetadata> tables = new ArrayList<>();

  private void putTableMetadata(Cardinality cardinality, String table, List<String> pkFields, List<String> skFields) {
    tables.add(new SearchTableMetadata(cardinality, table, pkFields, skFields));
  }

  private SearchDatabaseMetadata() {
    putTableMetadata(Cardinality.MAX, "EMAIL", List.of(SearchFormFields.email.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MAX, "LOY", List.of(SearchFormFields.loyaltyId.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MAX, "LOY2", List.of(SearchFormFields.tapAgentId.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.checkOutDate.name()));
    putTableMetadata(Cardinality.MAX, "TOK", List.of(SearchFormFields.token.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.HIGH, "CX", List.of(SearchFormFields.cancellationNumber.name()),
        List.of(SearchFormFields.checkInDate.name()));
    putTableMetadata(Cardinality.HIGH, "CF", List.of(SearchFormFields.confirmationNumber.name()),
        List.of(SearchFormFields.checkInDate.name()));
    putTableMetadata(Cardinality.HIGH, "3P", List.of(SearchFormFields.thirdPartyConfirmationNumber.name()),
        List.of(SearchFormFields.checkInDate.name()));
    putTableMetadata(Cardinality.MAX, "LINK", List.of(SearchFormFields.linkId.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "HOTEL",
        List.of(SearchFormFields.hotelMnemonic.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.surName.name(),
            SearchFormFields.givenName.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "IATA", Arrays.asList(SearchFormFields.travelAgentId.name(),
        SearchFormFields.hotelMnemonic.name()), Arrays.asList(SearchFormFields.checkInDate.name(),
        SearchFormFields.surName.name(), SearchFormFields.givenName.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "NAME1",
        List.of(SearchFormFields.surName.name(), SearchFormFields.givenName.name(), SearchFormFields.checkOutDate.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "NAME2",
        List.of(SearchFormFields.surName.name(), SearchFormFields.givenName.name(), SearchFormFields.checkInDate.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.checkOutDate.name(),
            SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "NAME3",
        List.of(SearchFormFields.surName.name(), SearchFormFields.givenName.name(), SearchFormFields.hotelMnemonic.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "NAME4",
        List.of(SearchFormFields.surName.name(), SearchFormFields.givenName.name(),
            SearchFormFields.last4CreditCardDigits.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));

    // new fields added for CRO searches
    putTableMetadata(Cardinality.MED, "CI",
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.last4CreditCardDigits.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "CO",
        Arrays.asList(SearchFormFields.checkOutDate.name(), SearchFormFields.last4CreditCardDigits.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "IATA2",
        Arrays.asList(SearchFormFields.travelAgentId.name(), SearchFormFields.last4CreditCardDigits.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "IATA3",
        Arrays.asList(SearchFormFields.travelAgentId.name(), SearchFormFields.surName.name(),
            SearchFormFields.givenName.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MED, "IATA4",
        Arrays.asList(SearchFormFields.travelAgentId.name(), SearchFormFields.surName.name()),
        Arrays.asList(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name()));
    putTableMetadata(Cardinality.MAX, "PHONE", List.of(SearchFormFields.phone.name()),
        List.of(SearchFormFields.checkInDate.name(), SearchFormFields.confirmationNumber.name(),
            SearchFormFields.checkOutDate.name()));
  }

  private static SearchDatabaseMetadata INSTANCE;

  public static synchronized SearchDatabaseMetadata getInstance() {
    if (INSTANCE == null) {
      INSTANCE = new SearchDatabaseMetadata();
    }
    return INSTANCE;
  }

  public List<SearchTableMetadata> findTablesByPk(BitSet fields) {
    return tables
        .stream()
        .filter(x -> x.pkMatches(fields))
        .collect(Collectors.toList());
  }

  public SearchTableMetadata findTableByPk(BitSet fields) {
    return tables
        .stream()
        .filter(x -> x.pkMatches(fields))
        .findFirst()
        .orElse(null);
  }
}
