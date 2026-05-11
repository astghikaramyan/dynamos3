package com.xyz.offer.sync.batch.processor;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.xyz.offer.sync.batch.constants.BatchConstants;
import com.xyz.offer.sync.batch.dynamoDao.offerBatchProcessor;
import com.xyz.offer.sync.batch.model.offerReservationBatchEntity;
import com.xyz.offer.sync.batch.model.offerReservationBatchIdEntity;
import com.xyz.offer.sync.batch.service.S3BatchService;
import com.xyz.offer.sync.batch.util.offerBatchUtil;

@Component
@EnableBatchProcessing
public class BatchProcessor {

  private static final Logger LOGGER = LoggerFactory.getLogger(BatchProcessor.class);

  @Autowired
  private JobBuilderFactory jobBuilderFactory;

  @Autowired
  private StepBuilderFactory stepBuilderFactory;

  @Autowired
  ApplicationContext applicationContext;

  @Autowired(required = true)
  private offerBatchUtil offerBatchUtil;

  @Autowired
  private offerBatchProcessor offerBatchProcessor;

  @Autowired
  private final AmazonS3 s3BatchClient;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  @Autowired
  private ResourceLoader resourceLoader;

  @Autowired
  private S3BatchService s3BatchService;

  @Autowired
  public BatchProcessor(AmazonS3 s3BatchClient, @Value("${amazon.aws.s3.bucketName}") String outboundBucket) {
    this.s3BatchClient = s3BatchClient;
    this.outboundBucket = outboundBucket;
  }

  @Bean
  public Job readBatchFilesJob() {
    return jobBuilderFactory
        .get("fileReader")
        .listener((StepExecutionListener) applicationContext.getBean("listener"))
        .incrementer(new RunIdIncrementer())
        .start(step())
        .build();

  }

  public Step step() {
    return stepBuilderFactory.get("step")
        .<String, String>chunk(250)
        .reader((FlatFileItemReader<String>) applicationContext.getBean("reader"))
        .writer(writer())
        .listener((StepExecutionListener) applicationContext.getBean("listener"))
        .allowStartIfComplete(true)
        .taskExecutor(taskExecutor())
        .build();
  }

  @Bean
  public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
    taskExecutor.setMaxPoolSize(250);
    taskExecutor.setCorePoolSize(250);
    taskExecutor.setQueueCapacity(1000);
    taskExecutor.afterPropertiesSet();
    return taskExecutor;
  }

  private void createofferReservationBatchIdEntity(String fileName, String key, String startDate,
                                                 String status, int totalCount, int errorCount) {
    offerReservationBatchEntity offerReservationBatchEntity = new offerReservationBatchEntity();

    offerReservationBatchIdEntity offerReservationBatchIdEntity = new offerReservationBatchIdEntity();
    String fileNameWithOutExt = FilenameUtils.removeExtension(fileName);
    String sk = getFileName(fileName);
    String pk = BatchConstants.PK_KEY + key;
    offerReservationBatchIdEntity.setPk(pk);
    offerReservationBatchIdEntity.setSk(sk);
    offerReservationBatchEntity.setofferReservationBatchIdEntity(offerReservationBatchIdEntity);
    offerReservationBatchEntity.setFileName(fileNameWithOutExt);
    offerReservationBatchEntity.setStartDate(startDate);
    String endDate = currentDateAndTime();
    offerReservationBatchEntity.setEndDate(endDate);
    offerReservationBatchEntity.setProcessTimeMs(getTimeInMs(startDate, endDate));
    offerReservationBatchEntity.setStatus(status);
    offerReservationBatchEntity.setTotalNoOfResults(String.valueOf(totalCount));
    offerReservationBatchEntity.setTotalNoOfSuccess(String.valueOf(totalCount - errorCount));
    offerReservationBatchEntity.setTotalNoOfFailures(String.valueOf(errorCount));
    Optional<String> hostname = Optional.ofNullable(System.getenv("HOSTNAME"));
    if (hostname.isPresent()) {
      offerReservationBatchEntity.setPodName(hostname.get());
    }
    offerBatchProcessor.save(offerReservationBatchEntity);
  }

  private void createErrorFile(String fileName,
                               String errors) {
    byte[] errorBytes = null;
    String errorFile = createErrorFileName(fileName);
    LOGGER.debug("errorFileName {} ", errorFile);
    try {
      errorBytes = errors.getBytes();
      s3BatchService.putPartFiles(errorBytes, errorFile);
      errorBytes = null;
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      if (errorBytes != null) {
        errorBytes = null;
      }
    }
  }

  @StepScope
  @Bean
  public StepExecutionListener listener(@Value("#{jobParameters['fileName']}") String fileName,
                                        @Value("#{jobParameters['key']}") String key,
                                        @Value("#{jobParameters['startDateAndTime']}") String startDate) {
    return new StepExecutionListener() {
      @Override
      public void beforeStep(StepExecution stepExecution) {
      }

      @Override
      public ExitStatus afterStep(StepExecution stepExecution) {
        if (stepExecution != null) {
          int writeCount = stepExecution.getWriteCount();
          LOGGER.debug("stepExecution {} ", stepExecution);
          LOGGER.debug("fileName {} and writeCount {} ", fileName, writeCount);
          BatchStatus batchStatus = stepExecution.getStatus();
          String status = BatchConstants.STATUS;
          if (batchStatus != null) {
            status = batchStatus.getBatchStatus().name();
          }
          String errors = null;
          Object completeError = stepExecution.getExecutionContext().get("completeError");
          if (completeError != null) {
            errors = (String) completeError;
          }
          int errorCount = 0;
          Object errorValue = stepExecution.getExecutionContext().get("errorCount");
          if (errorValue != null) {
            errorCount = (int) errorValue;
          }
          if (StringUtils.isNotBlank(errors)) {
            LOGGER.debug("Error File creation started {} ", errors);
            createErrorFile(fileName, errors);
            LOGGER.debug("Error File creation completed");
          }
          LOGGER.debug("Batch file metadata saving in to Dynamo started");
          createofferReservationBatchIdEntity(fileName, key, startDate, status, writeCount, errorCount);
          LOGGER.debug("Batch file metadata saving in to Dynamo completed");
          if (!stepExecution.getStatus().name().equalsIgnoreCase(BatchConstants.STATUS)) {
            deleteFiles(fileName);
          }
          LOGGER.info("Spring batch completed with fileName {} ", fileName);
        }
        return null;
      }
    };
  }

  //Read from S3
  @StepScope
  @Bean
  public FlatFileItemReader<String> reader(@Value("#{jobParameters['fileName']}") String fileName) throws IOException {
    FlatFileItemReader reader = new FlatFileItemReader<>();
    ByteArrayResource s3_bytes = null;
    byte[] bytes1 = null;
    S3ObjectInputStream objectContent = null;
    S3Object s3Object = null;
    try {
      // Get current size of heap in bytes
      long heapSize = Runtime.getRuntime().totalMemory();
      // Get maximum size of heap in bytes. The heap cannot grow beyond this size.
      // Any attempt will result in an OutOfMemoryException.
      long heapMaxSize = Runtime.getRuntime().maxMemory();
      // Get amount of free memory within the heap in bytes. This size will increase
      // after garbage collection and decrease as new objects are created.
      long heapFreeSize = Runtime.getRuntime().freeMemory();
      LOGGER.debug("heapSize {} and  heapMaxSize {} and heapFreeSize {} ", heapSize, heapMaxSize, heapFreeSize);
      LOGGER.debug("fileName  in batch processor{}", fileName);
      s3Object = s3BatchClient.getObject(outboundBucket, fileName);
      objectContent = s3Object.getObjectContent();
      bytes1 = objectContent.readAllBytes();
      s3_bytes = new ByteArrayResource(bytes1, "s3 bytes");
      reader.setResource(s3_bytes);
      reader.setLineMapper(new PassThroughLineMapper());
      return reader;
    } catch (Exception e) {
      LOGGER.error("Exception while preapring reader {}", ExceptionUtils.getStackTrace(e));
    } finally {
      LOGGER.debug("Closing the resources inside reader ");
      if (s3Object != null) {
        s3Object.close();
        s3Object = null;
      }
      if (reader != null) {
        reader.close();
      }
      if (s3_bytes != null) {
        s3_bytes = null;
      }
      if (objectContent != null) {
        objectContent.close();
        objectContent = null;
      }
      if (bytes1 != null) {
        bytes1 = null;
      }
    }
    return reader;
  }

  @Bean
  public ItemWriter<? super String> writer() {
    try {
      return new ItemWriter<String>() {
        private transient volatile List<String> errorList;
        private StepExecution stepExcecution;

        @BeforeStep
        public void setStepExecution(StepExecution stepExecution) {
          this.stepExcecution = stepExecution;
          this.errorList = new ArrayList<>();
        }

        @Override
        public void write(List<? extends String> list) throws Exception {
          //Non_Local
          list.stream().forEach((edaMessage) -> {
            try {
              String errorLine = offerBatchUtil.processReservations(edaMessage);
              if (StringUtils.isNotBlank(errorLine)) {
                errorList.add(errorLine);
              }
            } catch (IOException e) {
              LOGGER.error("Exception while processing the message {} ", ExceptionUtils.getStackTrace(e));
            }
          });
          try {
            String completeError = String.join("", errorList);
            stepExcecution.getExecutionContext().put("completeError", completeError);
            stepExcecution.getExecutionContext().put("errorCount", errorList.size());
          } catch (Exception e) {
            LOGGER.error("Exception while preparing errorMessage and errorCount {} ", ExceptionUtils.getStackTrace(e));
          }
        }
      };
    } catch (Exception e) {
      LOGGER.error("Exception while saving batch to the DB {}", ExceptionUtils.getStackTrace(e));
      return null;
    }
  }

  private String currentDateAndTime() {
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    LocalDateTime now = LocalDateTime.now();
    return dtf.format(now);
  }

  private Long getTimeInMs(String startDate, String endDate) {
    try {
      SimpleDateFormat sdf
          = new SimpleDateFormat(
          "yyyy-MM-dd HH:mm:ss");
      Date d1 = sdf.parse(startDate);
      Date d2 = sdf.parse(endDate);

      // Calculate time difference
      // in milliseconds
      return d2.getTime() - d1.getTime();
    } catch (Exception e) {
      LOGGER.error("Exception while finding the getTimeInMs {} ", ExceptionUtils.getStackTrace(e));
    }
    return null;
  }

  private String createErrorFileName(String fileName) {
    String errorFolder = BatchConstants.ERROR_FOLDER;
    String[] folders = fileName.split("/");
    String lastFileName = folders[folders.length - 1];
    String errorFileName = lastFileName.replace(".txt", "_error.txt");

    return errorFolder + errorFileName;
  }

  private String getFileName(String fileName) {

    String[] folders = fileName.split("/");
    return folders[folders.length - 1];
  }

  private void deleteFiles(String file) {
    try {
      LOGGER.debug("Delete file process started {} ", file);
      DeleteObjectRequest deleteObjRequest = new DeleteObjectRequest(outboundBucket,
          file);
      s3BatchClient.deleteObject(deleteObjRequest);
      LOGGER.debug("Delete file process completed {} ", file);
    } catch (Exception e) {
      LOGGER.error("Exception while deleting the files from s3 {} ", ExceptionUtils.getStackTrace(e));
    }
  }
}