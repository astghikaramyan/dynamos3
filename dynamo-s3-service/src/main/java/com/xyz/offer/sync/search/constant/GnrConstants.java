package com.xyz.offer.sync.search.constant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class offerConstants {

  public static final String DATA_VALIDATION_ERROR_CODE = "HRS_1000";
  public static final String GET_DATA_VALIDATION_ERROR_MESSAGE = "Data validation failures";
  public static final String SOURCE = "HRS";
  public static final String CRU_ERROR_CODE = "HRS_2000";
  public static final String CRU_VALIDATION_ERROR_MESSAGE = "CRU failures";
  public static final String DATE_FORMAT_ERROR_CODE = "HRS_1001";
  public static final String DATE_FORMAT_ERROR_MESSAGE = "{0} date must be in YYYY-MM-DD format";
  public static final String CHECK_OUT_DATE_ONLY_ERROR_CODE = "HRS_1002";
  public static final String CHECK_OUT_DATE_ONLY_ERROR_MESSAGE = "Start Date must be specified";
  public static final String CHECK_IN_DATE_LESS_THAN_TWO_YEARS_ERROR_CODE = "HRS_1003";
  public static final String CHECK_IN_DATE_LESS_THAN_TWO_YEARS_ERROR_MESSAGE
      = "The start date greater than two year from today";
  public static final String CHECK_IN_DATE_LESS_THAN_CHECK_OUT_ERROR_CODE = "HRS_1004";
  public static final String CHECK_IN_DATE_LESS_THAN_CHECK_OUT_ERROR_MESSAGE
      = "The start date must not be after the End date";
  public static final String CHECK_IN_DATE_EQUAL_TO_CHECK_OUT_ERROR_CODE = "HRS_1005";
  public static final String CHECK_IN_DATE_EQUAL_TO_CHECK_OUT_ERROR_MESSAGE
      = "The end date cannot be equal to the start date";
  public static final String CREDIT_CARD_NUMBER_ONLY_ERROR_CODE = "HRS_1006";
  public static final String CREDIT_CARD_NUMBER_ONLY_ERROR_MESSAGE = "Credit card must be numeric";
  public static final String LOYALTY_ID_NUMBER_ONLY_ERROR_CODE = "HRS_1007";
  public static final String LOYALTY_ID_NUMBER_ONLY_ERROR_MESSAGE = "Loyalty must be numeric";
  public static final String TRAVEL_AGENT_NUMBER_ONLY_ERROR_CODE = "HRS_1008";
  public static final String TRAVEL_AGENT_NUMBER_ONLY_ERROR_MESSAGE = "Travel Agent must be numeric";
  public static final String LOYALTY_NINE_DIGITS_ONLY_ERROR_CODE = "HRS_1009";
  public static final String LOYALTY_NINE_DIGITS_ONLY_ERROR_MESSAGE = "Loyalty must be at least 9 digits";
  public static final String HOTEL_CODE_FIVE_CHARACTERS_ONLY_ERROR_CODE = "HRS_1010";
  public static final String HOTEL_CODE_FIVE_CHARACTERS_ONLY_ERROR_MESSAGE = "Hotel Code must be at 5 characters";
  public static final String SEARCH_CRITERIA_ERROR_CODE = "HRS_1011";
  public static final String SEARCH_CRITERIA_ERROR_MESSAGE = "Criteria must include one of these - Credit Card,";
  public static final String SEARCH_CRITERIA_ERROR_MESSAGE_1
      = "Confirmation #, Cancel #, Last Name,Travel Agent #, Loyalty ID,";

  public static final String SEARCH_CRITERIA_ERROR_MESSAGE_2 = "Email Address, or both Hotel Code and Check in Date";
  public static final String CONFIRMATION_NUMBER_ONLY_ERROR_CODE = "HRS_1012";
  public static final String CONFIRMATION_NUMBER_ONLY_ERROR_MESSAGE = "Confirmation Number must be numeric";
  public static final String CANCELLATION_NUMBER_ONLY_ERROR_CODE = "HRS_1013";
  public static final String CANCELLATION_NUMBER_ONLY_ERROR_MESSAGE = "Cancellation Number must be numeric";
  public static final String BOTH_CAN_AND_CON_ERROR_CODE = "HRS_1014";
  public static final String BOTH_CAN_AND_CON_ERROR_MESSAGE = "May not have both Cancel Number and Confirmation #";
  public static final String FIRST_NAME_WITH_OUT_LAST_NAME_ERROR_CODE = "HRS_1015";
  public static final String FIRST_NAME_WITH_OUT_LAST_NAME_ERROR_MESSAGE
      = "First Name cannot be specified without Last Name";
  public static final String LAST_NAME_MINIMUM_CHARACTERS_ERROR_CODE = "HRS_1016";
  public static final String LAST_NAME_MINIMUM_CHARACTERS_ERROR_MESSAGE
      = "Last Name must contain a minimum of 2 characters";
  public static final String PAGE_SIZE_EXCEEDS_NINE_HUNDRED_ERROR_CODE = "HRS_1017";
  public static final String PAGE_SIZE_EXCEEDS_NINE_HUNDRED_ERROR_MESSAGE
      = "Page size request cannot be greater than 900";
  public static final String NO_OF_RESULTS_EXCEEDS_NINE_HUNDRED_ERROR_CODE = "HRS_1018";
  public static final String NO_OF_RESULTS_EXCEEDS_NINE_HUNDRED_ERROR_MESSAGE = "More than 900 records found. "
      + " Please narrow search criteria";
  public static final String LOW_CORDIALITY_ERROR_CODE = "HRS_1030";
  public static final String LOW_CORDIALITY_ERROR_MESSAGE = "Criteria must include one of these - Hotel Code, "
      + "Confirmation #, Cancel #, External #, Loyalty ID, or Email along with the search ";

  public static final String NO_RECORDS_FOUND_ERROR_CODE = "HRS_1019";
  public static final String NO_RECORDS_FOUND_ERROR_MESSAGE = "Unable to find any guest records with the search criteria "
      + " provided. Please verify or refine the search criteria";
  public static final String CONFIRMATION_NUMBER_NOT_SET_ERROR_CODE = "HRS_1020";
  public static final String CONFIRMATION_NUMBER_NOT_SET_ERROR_MESSAGE = "Missing confirmation number.";
  public static final String CONFIRMATION_DATE_NOT_SET_ERROR_CODE = "HRS_1021";
  public static final String CONFIRMATION_DATE_NOT_SET_ERROR_MESSAGE = "Missing confirmation date.";
  public static final String IMAGE_ID_NOT_SET_ERROR_CODE = "HRS_1022";
  public static final String IMAGE_ID_NOT_SET_ERROR_MESSAGE = "Missing image ID.";
  public static final String PROCESSOR_FAILURE_ERROR_CODE = "HRS_1023";
  public static final String PROCESSOR_FAILURE_ERROR_MESSAGE = "Unknown error during comparison.";
  public static final String CURRENT_IMAGE_UNAVAILABLE_ERROR_CODE = "HRS_1024";
  public static final String CURRENT_IMAGE_UNAVAILABLE_ERROR_MESSAGE = "Requested image {0} is not available.";
  public static final String PREVIOUS_IMAGE_UNAVAILABLE_ERROR_CODE = "HRS_1025";
  public static final String PREVIOUS_IMAGE_UNAVAILABLE_ERROR_MESSAGE = "No change to display";
  public static final String EXCEPTION_OCCURS_ERROR_CODE = "HRS_1026";
  public static final String EXCEPTION_OCCURS_ERROR_MESSAGE = "Exception while fetching reservation";
  public static final String NO_RESERVATION_CODE = "HRS_1027";
  public static final String NO_RESERVATION_MESSAGE = "Reservation Unavailable";
  public static final String KEY_NOT_FOUND_ERROR_CODE = "HRS_1028";
  public static final String KEY_NOT_FOUND_ERROR_MESSAGE = "Reservation Key not found";
  public static final String S_3_CONNECTION_ERROR_CODE = "HRS_1029";
  public static final String S_3_CONNECTION_ERROR_MESSAGE = "DynamoDB S3 Connection failure/Bucket not found";
  public static final String KEY_NOT_FOUND = "ERROR_KEY_NOT_FOUND";
  public static final String ERROR_CONNECTION = "ERROR_CONNECTION";

  public static final String HOTEL_CODE_NOT_SET_ERROR_CODE = "HRS_1030";
  public static final String HOTEL_CODE_NOT_SET_ERROR_MESSAGE = "Hotel mnemonic must be provided.";
  public static final String DATE_ERROR_CODE = "HRS_1031";
  public static final String DATE_ERROR_MESSAGE = "Date requested must be equal or earlier than today.";
  public static final String QUATER_ERROR_CODE = "HRS_1032";
  public static final String QUATER_ERROR_MESSAGE = "Date must be inside of current quarter";
  public static final String DATE_NOT_SET_ERROR_CODE = "HRS_1033";
  public static final String DATE_NOT_SET_ERROR_MESSAGE = "Date must be provided.";
  public static final String INVALID_ROLE_ERROR_CODE = "HRS_1034";
  public static final String INVALID_ROLE_ERROR_MESSAGE = "Invalid Role.";
  public static final String USER_INFO_INVALID_ROLE_ERROR_CODE = "HRS_1041";
  public static final String USER_INFO_INVALID_ROLE_ERROR_MESSAGE = "User Info Invalid";
  public static final String USER_INFO_CONNECTION_ERROR_CODE = "HRS_1042";
  public static final String USER_INFO_CONNECTION_ERROR_MESSAGE = "User Info Service Unavailable";
  public static final String MEMBER_PROFILE_ERROR_CODE = "HRS_1043";
  public static final String MEMBER_PROFILE_ERROR_MESSAGE = "Sorry, we could not locate a rewards club member for number.";
  public static final String MEMBER_PROFILE_SPRE_ERROR_CODE = "HRS_1044";
  public static final String MEMBER_PROFILE_SPRE_ERROR_MESSAGE
      = "Sorry, this guest does not qualify for this Diamond or Platinum Elite benefit.";
  public static final String MEMBER_PROFILE_MISMATCH_ERROR_CODE = "HRS_1045";
  public static final String MEMBER_PROFILE_MISMATCH_ERROR_MESSAGE
      = "Sorry, the member number does not match to the confirmation number";
  public static final String MSG_INCOMPLETE_DATA_ERROR_CODE = "HRS_1046";
  public static final String MSG_INCOMPLETE_DATA_ERROR_MESSAGE
      = "Sorry, there is not enough information to complete your request.";
  public static final String MSG_CONF_NUMBER_NOT_FOUND_ERROR_CODE = "HRS_1047";
  public static final String MSG_CONF_NUMBER_NOT_FOUND_ERROR_MESSAGE
      = "Sorry, we could not locate a reservation for confirmation number";
  public static final String MSG_NOT_ACTIVE_RESERVATION_ERROR_CODE = "HRS_1048";
  public static final String MSG_NOT_ACTIVE_RESERVATION_ERROR_MESSAGE
      = "Sorry, the reservation is no longer active. Email cannot be sent to the guest.";
  public static final String MSG_TIMEBOXING_UPPER_BOUND_ERROR_CODE = "HRS_1049";
  public static final String MSG_TIMEBOXING_UPPER_BOUND
      = "Sorry, this email can only be sent up to %d hrs before the hotel check-in time.";

  public static final String MSG_TIMEBOXING_LOWER_BOUND_ERROR_CODE = "HRS_1050";
  public static final String MSG_TIMEBOXING_LOWER_BOUND
      = "Sorry, the window to send out the room upgrade email has passed. "
      + "Please inform the guest of their room upgrade at check-in.";
  public static final String MSG_NO_GUEST_IDENTIFIER_LOYALTY_ERROR_CODE = "HRS_1052";
  public static final String MSG_NO_GUEST_IDENTIFIER_LOYALTY_ERROR_MESSAGE
      = "Sorry, we do not have enough information on the guest to send an email to them.";

  public static final String MSG_NO_ACTIVE_SEGMENTS_ERROR_CODE = "HRS_1053";
  public static final String MSG_NO_ACTIVE_SEGMENTS_ERROR_MESSAGE
      = "Sorry, there are no active segments for the confirmation number supplied.";

  public static final String COMM_ESB_FAILURE_ERROR_CODE = "HRS_1054";
  public static final String COMM_ESB_FAILURE_ERROR_MESSAGE
      = "Sorry, there is not enough information to complete your request. No email has been sent to the guest.";
  public static final String COMM_ESB_EMAIL_STATUS_FAILURE_ERROR_CODE = "HRS_1055";
  public static final String COMM_ESB_EMAIL_STATUS_FAILURE_ERROR_MESSAGE
      = " has been contacted already for this same email on ";

  public static final String LINK_ID_NOT_ALONE_ERROR_CODE = "HRS_1056";
  public static final String LINK_ID_NOT_ALONE_ERROR_MESSAGE = "LinkID can only be used alone in a search";

  public static final int TIMEBOXING_CHECKIN_LOWER_BOUND_HRS = 5;
  public static final int TIMEBOXING_CHECKIN_UPPER_BOUND_HRS = 48;
  public static final int TIMEBOXING_DEFAULT_LOWER_BOUND_HRS = 24;

  public static final int TIMEBOXING_DEFAULT_UPPER_BOUND_HRS = 72;
  public static final String DEFAULT_CHECKIN_TIME_15_00_00 = "15:00:00";
  public static final String DEFAULT_CHECKOUT_TIME_11_00_00 = "11:00:00";

  public static final String DETAILS = "details";
  public static final String DEFAULT_LANGUAGE = "en_US";
  public static final String DIAMOND_ELITE = "DIAMOND ELITE";

  public static List<String> ignoreList = new ArrayList<>();

  public static Map<String, String> partitionEntries = new HashMap<>();

  public static final String EVENT_TYPE = "eventType";
  public static final String CONFIRMATION_NBR = "confirmationNumber";
  public static final String CONFIRMATION_DATE = "confirmationDate";
  public static final String MEMBERSHIP_NBR = "membershipNumber";
  public static final String FIELDSET = "fieldset";
  public static final String HOTEL_CODE = "hotel";
  public static final String IS_DESTINED_AGENT = "isDestinedAgent";
  public static final String IS_TAP_AGENT = "isTapAgent";
  public static final String TAP_AGENT_ID = "tapAgentId";
  public static final String RATE_PLAN_CODE = "ratePlanCode";

  static {
    partitionEntries.put("CX", "cx");
    partitionEntries.put("RES", "cf");
    partitionEntries.put(offerConstants.PK_EMAIL, "em");
    partitionEntries.put("3P", "3p");
    partitionEntries.put("TOK", "cc");
    partitionEntries.put(offerConstants.PK_HOTEL, "mn");
    partitionEntries.put("IATA", "iata");
    partitionEntries.put("LOY", "ly");
  }

  static {
    ignoreList.add("generationTime");
    ignoreList.add("modificationChanges");
  }

  //Search screen inputs
  public static final String CANCEL = "CX#";
  public static final String CANCEL_SK = "CXSK#";
  public static final String HOTEL = "HOTEL#";
  public static final String HOTEL_SK = "HOTELSK#";
  public static final String EMAIL = "EMAIL#";
  public static final String EMAIL_SK = "EMAILSK#";
  public static final String IATA = "IATA#";
  public static final String IATA_SK = "IATASK#";
  public static final String LOY = "LOY#";
  public static final String LOY2 = "LOY2#";
  public static final String LOY_SK = "LOYSK#";
  public static final String LOY2_SK = "LOY2SK#";
  public static final String RES = "RES#";
  public static final String THIRDPARTY_CF_NBR = "3P#";
  public static final String THIRDPARTY_CF_NBR_SK = "3PSK#";
  public static final String TOKEN = "TOK#";
  public static final String TOKEN_SK = "TOKSK#";
  public static final String CF = "CF#";
  public static final String CF_SK = "CFSK#";
  public static final String CI = "CI#";
  public static final String CI_SK = "CISK#";
  public static final String CO = "CO#";
  public static final String CO_SK = "COSK#";
  public static final String IATA2 = "IATA2#";
  public static final String IATA2_SK = "IATA2SK#";
  public static final String IATA3 = "IATA3#";
  public static final String IATA3_SK = "IATA3SK#";
  public static final String IATA4 = "IATA4#";
  public static final String IATA4_SK = "IATA4SK#";
  public static final String LINK = "LINK#";
  public static final String LINK_SK = "LINKSK#";
  public static final String PHONE = "PHONE#";
  public static final String PN_SK = "PHONESK#";
  //Dynamo attributes

  public static final String CC = "cc";
  public static final String MN = "mn";
  public static final String CD = "cd";
  public static final String CONFIRMATION = "cf";
  public static final String IM = "im";
  public static final String ATTRIBUTE_CI = "ci";
  public static final String GN = "gn";
  public static final String ATTRIBUTE_CO = "co";
  public static final String CX = "cx";
  public static final String V = "v";
  public static final String SN = "sn";
  public static final String THIRD_PARTY = "3p";
  public static final String EM = "em";
  public static final String LY = "ly";
  public static final String IATA1 = "iata";
  public static final String LINKID = "linkId";
  public static final String LINKTYPE = "linkType";
  public static final String RESSUBTYPE = "reservationSubType";
  public static final String PHONE_NUMBER = "phone";

  //Dynamo search

  public static final String SEP = "#";
  public static final String SEP_VAL = ":";
  public static final String PERCENT = "%";
  public static final String AND = " and ";
  public static final String BETWEEN = "#co BETWEEN :v0 AND :v0p2";
  public static final String V_0 = ":v0";
  public static final String V_0_P_2 = ":v0p2";
  public static final String EQUAL = " = ";
  public static final String ZERO = "0";
  public static final String ONE = "01";
  public static final String HYPHEN = "-";
  public static final String GREATER_EQUAL = " >= ";
  public static final String LESS_THAN_EQUAL = " <= ";
  public static final String CONTAINS = "contains(#sn, :sn)";
  public static final String CONTAINS_CC_CC = "contains(#cc, :cc)";
  public static final String BEGINS_WITH = "begins_with(#sn, :sn)";
  public static final String GET = "get";
  public static final String GET_CLASS = "getClass";
  public static final String SEARCH_CRITERIA = "CF:{0} and CD:{1} and imageId:{2}";
  public static final String SEARCH_CRITERIA_WITH_OUT_IMAGE_ID = "CF:{0} and CD:{1}";
  public static final String RETRIEVE = "RETRIEVE";
  public static final String SEARCH_STRING = "SEARCH";

  //currency converter

  public static final String USD = "USD";
  public static final String DEFAULT_CURRENCY = "1";
  public static final String VERSION_V_2 = "V2";
  public static final String PROPERTY_CURRENCY = "propertyCurrency";
  public static final String CHECK_OUT_DATE1 = "checkOutDate";

  public static final String DATE = "date";
  public static final String SOURCE_CURRENCY_CODE = "sourceCurrencyCode";
  public static final String DEST_CURRENCY_CODE = "destCurrencyCode";
  //headers
  public static final String HEADER_CACHE_CONTROL = "cache-control";
  public static final String HEADER_xyz_LANGUAGE = "xyz-Language";
  public static final String HEADER_CACHE_CONTROL_VALUE = "no-cache";
  public static final String HEADER_xyz_LANGUAGE_VALUE = "es-US";

  public static final String offer_SYNC = "offer-sync";
  public static final String UNDER_SCORE = "_";
  public static final String VERSION_V_3 = "V3";
  public static final String VERSION_UNKNOWN = "UNKNOWN";

  //PK mapping
  public static final String PK_EMAIL = "EMAIL";
  public static final String PK_LOY = "LOY";
  public static final String PK_LOY2 = "LOY2";
  public static final String PK_TOK = "TOK";
  public static final String PK_CX = "CX";
  public static final String PK_CF = "CF";
  public static final String PK_3P = "3P";
  public static final String PK_HOTEL = "HOTEL";
  public static final String PK_IATA = "IATA";
  public static final String PK_CI = "CI";
  public static final String PK_CO = "CO";
  public static final String PK_IATA2 = "IATA2";
  public static final String PK_IATA3 = "IATA3";
  public static final String PK_IATA4 = "IATA4";
  public static final String PK_LINK = "LINK";
  public static final String PK_PHONE = "PHONE";

  public static final String PK_NAME1 = "NAME1";
  public static final String PK_NAME2 = "NAME2";
  public static final String PK_NAME3 = "NAME3";
  public static final String PK_NAME4 = "NAME4";

  // Primary Key Prefixes for Name-based searches
  public static final String NAME1 = "NAME1#";
  public static final String NAME2 = "NAME2#";
  public static final String NAME3 = "NAME3#";
  public static final String NAME4 = "NAME4#";

  // Sort Key Prefixes for Name-based searches
  public static final String NAME1_SK = "NAME1SK#";
  public static final String NAME2_SK = "NAME2SK#";
  public static final String NAME3_SK = "NAME3SK#";
  public static final String NAME4_SK = "NAME4SK#";

  public static final String PK = "pk";
  public static final String SK = "sk";

  public static final String PK_KEY = "#pk = :pk";
  public static final String SK_KEY = "#sk = :sk";

  //begins_with(#sn, :sn)
  public static final String SK_KEY_BEGINS_WITH = "begins_with(#sk, :sk)";

  public static final String CHECK_IN_DATE = "checkindate";
  public static final String CHECK_OUT_DATE = "checkoutdate";
  public static final String LAST_4_CREDIT_CARD_DIGITS = "last4creditcarddigits";
  public static final String CONFIRMATION_NUMBER = "confirmationnumber";
  public static final String CANCELLATION_NUMBER = "cancellationnumber";
  public static final String GIVEN_NAME = "givenname";
  public static final String SURNAME = "surname";
  public static final String LOYALTY_ID = "loyaltyid";
  public static final String SEARCH_KEY_EMAIL = "email";
  public static final String HOTEL_MNEMONIC = "hotelmnemonic";

  public static final String TRAVEL_AGENT_ID = "travelagentid";
  public static final String THIRD_PARTY_CONFIRMATION_NUMBER = "thirdpartyconfirmationnumber";
  public static final String TOKEN_STRING = "token";
  //Permissions
  public static final String ROLE = "ROLE#";
  public static final String ROLE_WEBoffer = "ROLE#WEBoffer";

  public static final String CUSTOMER = "customer";
  public static final String HRP = "hrp";
  public static final String HOSTNAME = "HOSTNAME";
  public static final String ENV = "ENV";
  public static final String STG = "stg";
  public static final String NON_PROD = "nonprod";
  public static final String SUCCESS = "200";
  public static final String ERROR_CODE = "500";

  public static final String LOG_ACTIVITY_MESSAGE_SUCCESS = "User Activity successfully completed";
  public static final String LOG_ACTIVITY_MESSAGE_EXCEPTION = "User Activity resulted in exception";
  public static final String SLASH = "/";
  //Apigee
  public static final String API_KEY = "X-xyz-API-KEY";
  public static final String USER_AGENT = "User-Agent";
  public static final String AUTHORIZATION = "Authorization";
  public static final String USER_AGENT_VALUE = "offerESB to APIGee";
  public static final String xyz_TRANSACTION_ID = "xyz-TransactionId";
  public static final String xyz_CLIENT_TOKEN = "xyz-CLIENT-TOKEN";
  public static final String SPRE = "SPRE";
  public static final String PLTN = "PLTN";

  private offerConstants() {
  }
}