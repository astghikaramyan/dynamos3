package com.xyz.offer.sync.batch.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.xyz.offer.sync.batch.constants.BatchConstants;
import com.xyz.offer.sync.batch.dao.offerBatchDao;
import com.xyz.offer.sync.batch.dynamoDao.offerBatchProcessor;
import com.xyz.offer.sync.batch.model.offerReservationBatchEntity;
import com.xyz.offer.sync.batch.model.offerReservationBatchIdEntity;
import com.xyz.offer.sync.batch.util.offerBatchUtil;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
public class offerBatchService {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerBatchService.class);

  @Autowired
  private offerBatchProcessor offerBatchProcessor;

  @Autowired
  private offerBatchDao offerBatchDao;

  @Autowired
  private offerBatchUtil offerBatchUtil;

  @Autowired
  private AmazonS3 s3BatchClient;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  @Autowired
  private ResourceLoader resourceLoader;

  @Autowired
  JobLauncher jobLauncher;

  @Autowired
  Job job;

  @Async("asyncExecutor")
  public BatchStatus executeJob(String fileName, String key) {
    JobExecution jobExecution = null;
    try {
      String startTime = currentDateAndTime();
      createofferReservationBatchIdEntity(fileName, key, startTime);
      JobParameters parameters = new JobParametersBuilder()
          .addString("fileName", fileName)
          .addString("key", key)
          .addString("startDateAndTime", startTime)
          .toJobParameters();
      LOGGER.info("Spring batch started with fileName {} ", fileName);

      jobExecution = jobLauncher.run(job, parameters);
    } catch (Exception e) {
      LOGGER.error("Exception while processing the jobExecution {} ", ExceptionUtils.getStackTrace(e));
    }
    return BatchStatus.COMPLETED;
  }

  private void createofferReservationBatchIdEntity(String fileName,
                                                 String key,
                                                 String startDate
  ) {
    offerReservationBatchEntity offerReservationBatchEntity = new offerReservationBatchEntity();

    offerReservationBatchIdEntity offerReservationBatchIdEntity = new offerReservationBatchIdEntity();
    String fileNameWithOutExt = FilenameUtils.removeExtension(fileName);
    String sk = offerBatchDao.getFileNameWithExt(fileName);
    String pk = BatchConstants.PK_KEY + key;
    offerReservationBatchIdEntity.setPk(pk);
    offerReservationBatchIdEntity.setSk(sk);
    offerReservationBatchEntity.setofferReservationBatchIdEntity(offerReservationBatchIdEntity);
    offerReservationBatchEntity.setFileName(fileNameWithOutExt);
    offerReservationBatchEntity.setStartDate(startDate);
    String endDate = "EMPTY";
    offerReservationBatchEntity.setEndDate(endDate);
    offerReservationBatchEntity.setProcessTimeMs(0L);
    offerReservationBatchEntity.setStatus(BatchStatus.STARTED.toString());
    offerReservationBatchEntity.setTotalNoOfResults("0");
    offerReservationBatchEntity.setTotalNoOfSuccess("0");
    offerReservationBatchEntity.setTotalNoOfFailures("0");
    Optional<String> hostname = Optional.ofNullable(System.getenv("HOSTNAME"));
    if (hostname.isPresent()) {
      offerReservationBatchEntity.setPodName(hostname.get());
    }
    offerBatchProcessor.save(offerReservationBatchEntity);
  }

  public BatchStatus processBatches(String fromDate, String toDate) throws Exception {
    //1. Get the dates
    List<String> dates = dateDifference(fromDate, toDate);
    //2. Get the file names for each date
    Map<String, List<String>> filesMap = getFileNames(dates);
    LOGGER.debug("filesMap {} ", filesMap);
    //3. process each file in loop
    if (filesMap != null) {
      offerBatchDao.processFiles(filesMap);
    }
    return BatchStatus.COMPLETED;
  }

  public Map<String, List<String>> getFileNames(List<String> dates) {
    Map<String, List<String>> filesMap = new HashMap<>();
    for (String key : dates) {
      List<String> list = fetchFilesFromFolder(key);
      if (list != null) {
        filesMap.put(key, list);
      }
    }
    return filesMap;
  }

  public List<String> dateDifference(String fromDate, String toDate) {
    //2021-01-01
    List<String> dates = new ArrayList<String>();
    try {
      DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      Date startDate = (Date) formatter.parse(fromDate);
      Date endDate = (Date) formatter.parse(toDate);
      long interval = 24 * 1000 * 60 * 60;
      long endTime = endDate.getTime();
      long curTime = startDate.getTime();
      while (curTime <= endTime) {
        dates.add(formatter.format(new Date(curTime)));
        curTime += interval;
      }
    } catch (Exception e) {
      LOGGER.error("Exception while finding the date difference {} ", ExceptionUtils.getStackTrace(e));
    }
    return dates;
  }

  public List<String> fetchFilesFromFolder(String folderName) {
    try {
      folderName = BatchConstants.PARENT_FOLDER + folderName;
      List<String> keysList = new ArrayList<>();
      ListObjectsRequest request = new ListObjectsRequest();
      request.setBucketName(outboundBucket);
      request.setPrefix(folderName);
      ObjectListing objectListing = s3BatchClient.listObjects(request);
      if (objectListing != null) {
        List<S3ObjectSummary> objectSummaries = objectListing.getObjectSummaries();
        for (S3ObjectSummary s3ObjectSummary : objectSummaries) {
          LOGGER.debug("s3ObjectSummary {} ", s3ObjectSummary);
          keysList.add(s3ObjectSummary.getKey());
        }
      }
      return keysList;
    } catch (Exception e) {
      LOGGER.error("Exception while fetching the files from s3 {} ", ExceptionUtils.getStackTrace(e));
      return null;
    }
  }

  private String currentDateAndTime() {
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    LocalDateTime now = LocalDateTime.now();
    return dtf.format(now);
  }
}

