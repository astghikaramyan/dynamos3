package com.xyz.offer.sync.search.searchUtil;

import java.util.BitSet;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.xyz.offer.sync.search.model.SearchFormFields;
import com.xyz.offer.sync.search.model.request.offerReservationRequest;

public class BitSetUtils {
  public static long bitSetToLong(BitSet bitSet) {
    if (bitSet.cardinality() > 0) {
      long[] value = bitSet.toLongArray();
      return value[0];
    } else {
      return 0;
    }
  }

  public static BitSet bitSetFromFields(List<String> fields) {
    BitSet result = new BitSet();
    fields.stream().forEach(field -> {
      switch (field) {
        case "email": {
          result.set(SearchFormFields.email.ordinal());
          break;
        }
        case "loyaltyId": {
          result.set(SearchFormFields.loyaltyId.ordinal());
          break;
        }
        case "token": {
          result.set(SearchFormFields.token.ordinal());
          break;
        }
        case "cancellationNumber": {
          result.set(SearchFormFields.cancellationNumber.ordinal());
          break;
        }
        case "confirmationNumber": {
          result.set(SearchFormFields.confirmationNumber.ordinal());
          break;
        }
        case "thirdPartyConfirmationNumber": {
          result.set(SearchFormFields.thirdPartyConfirmationNumber.ordinal());
          break;
        }
        case "checkInDate": {
          result.set(SearchFormFields.checkInDate.ordinal());
          break;
        }
        case "checkOutDate": {
          result.set(SearchFormFields.checkOutDate.ordinal());
          break;
        }
        case "givenName": {
          result.set(SearchFormFields.givenName.ordinal());
          break;
        }
        case "hotelMnemonic": {
          result.set(SearchFormFields.hotelMnemonic.ordinal());
          break;
        }
        case "last4CreditCardDigits": {
          result.set(SearchFormFields.last4CreditCardDigits.ordinal());
          break;
        }
        case "surName": {
          result.set(SearchFormFields.surName.ordinal());
          break;
        }
        case "travelAgentId": {
          result.set(SearchFormFields.travelAgentId.ordinal());
          break;
        }
        case "linkId": {
          result.set(SearchFormFields.linkId.ordinal());
          break;
        }
        case "phone": {
          result.set(SearchFormFields.phone.ordinal());
          break;
        }
        case "tapAgentId": {
          result.set(SearchFormFields.tapAgentId.ordinal());
          break;
        }
        default: {
          break;
        }
      }
    });
    return result;
  }

  public static BitSet bitSetFromFields(offerReservationRequest rq) {
    BitSet result = new BitSet();
    setBitIfPopulated(rq.getEmail(), result, SearchFormFields.email.ordinal());
    setBitIfPopulated(rq.getLoyaltyId(), result, SearchFormFields.loyaltyId.ordinal());
    setBitIfPopulated(rq.getToken(), result, SearchFormFields.token.ordinal());
    setBitIfPopulated(rq.getCancellationNumber(), result, SearchFormFields.cancellationNumber.ordinal());
    setBitIfPopulated(rq.getConfirmationNumber(), result, SearchFormFields.confirmationNumber.ordinal());
    setBitIfPopulated(rq.getThirdPartyConfirmationNumber(), result, SearchFormFields.thirdPartyConfirmationNumber.ordinal());
    setBitIfPopulated(rq.getCheckInDate(), result, SearchFormFields.checkInDate.ordinal());
    setBitIfPopulated(rq.getCheckOutDate(), result, SearchFormFields.checkOutDate.ordinal());
    setBitIfPopulated(rq.getGivenName(), result, SearchFormFields.givenName.ordinal());
    setBitIfPopulated(rq.getHotelMnemonic(), result, SearchFormFields.hotelMnemonic.ordinal());
    setBitIfPopulated(rq.getLast4CreditCardDigits(), result, SearchFormFields.last4CreditCardDigits.ordinal());
    setBitIfPopulated(rq.getSurName(), result, SearchFormFields.surName.ordinal());
    setBitIfPopulated(rq.getTravelAgentId(), result, SearchFormFields.travelAgentId.ordinal());
    setBitIfPopulated(rq.getLinkId(), result, SearchFormFields.linkId.ordinal());
    setBitIfPopulated(rq.getPhone(), result, SearchFormFields.phone.ordinal());
    setBitIfPopulated(rq.getTapAgentId(), result, SearchFormFields.tapAgentId.ordinal());
    return result;
  }

  private static void setBitIfPopulated(String field, BitSet bitSet, int ordinal) {
    if (StringUtils.isNotBlank(field)) {
      bitSet.set(ordinal);
    }
  }
}
