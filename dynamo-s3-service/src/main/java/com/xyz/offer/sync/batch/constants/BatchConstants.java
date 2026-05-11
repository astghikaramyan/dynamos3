package com.xyz.offer.sync.batch.constants;

public class BatchConstants {

  public static final String FROM_DATE_NOT_SET_ERROR_CODE = "HRS_1028";
  public static final String FROM_DATE_NOT_SET_ERROR_MESSAGE = "Missing fromDate.";
  public static final String TO_DATE_NOT_SET_ERROR_CODE = "HRS_1029";
  public static final String TO_DATE_NOT_SET_ERROR_MESSAGE = "Missing toDate.";
  public static final String BATCH_FILE_NOT_EXIST_ERROR_CODE = "HRS_1030";
  public static final String BATCH_FILE_NOT_EXIST_ERROR_MESSAGE = "No batch available for the date range";
  public static final String FETCH_FROM_S3_FAILS_ERROR_CODE = "HRS_1031";
  public static final String FETCH_FROM_S3_FAILS_ERROR_MESSAGE = "Fetching data from AWS S3 fails";
  public static final String SOURCE_FOLDER = "SYNC_RES_EXTRACT/{0}/{1}";
  public static final String DEST_FOLDER = "BatchFiles/ProcessedBatchFiles/";
  public static final String ERROR_FOLDER = "BatchFiles/ErrorBatchFiles/";
  public static final String PART_FILE_NAME
      = "BatchFiles/InProgressBatchFiles/partFiles/SYNC_RES_EXTRACT_{0}/SYNC_RES_EXTRACT_{1}_{2}.txt";
  public static final String PARENT_FOLDER = "SYNC_RES_EXTRACT/";
  public static final String PK_KEY = "SYNC_RES_EXTRACT#";

  public static final long BASE_RANGE = 100000000L;
  public static final long START_RANGE = 0L;
  public static final long END_RANGE = 100000000L;

  public static final String STATUS = "FAILED";

  //headers
  public static final String FILE_NAME = "fileName";
  public static final String KEY = "key";

  private BatchConstants() {
  }
}
