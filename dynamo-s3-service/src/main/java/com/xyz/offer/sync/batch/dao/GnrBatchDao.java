package com.xyz.offer.sync.batch.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.xyz.offer.sync.batch.constants.BatchConstants;
import com.xyz.offer.sync.batch.processor.BatchProcessor;
import com.xyz.offer.sync.batch.service.JobExecutionService;
import com.xyz.offer.sync.batch.service.S3BatchService;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
public class offerBatchDao {

  @Autowired
  BatchProcessor batchProcessor;

  @Autowired
  JobLauncher jobLauncher;

  @Autowired
  private S3BatchService s3BatchService;

  @Autowired
  Job job;

  @Autowired
  private AmazonS3 s3BatchClient;

  @Autowired
  private JobExecutionService jobExecutionService;

  @Value("${amazon.aws.s3.bucketName}")
  private String outboundBucket;

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerBatchDao.class);

  public BatchStatus importBatches(Map<String, List<String>> listMap, Map<String, List<String>> filesMap) {
    int jobSize = 0;
    Set<String> keys = listMap.keySet();
    for (String key : keys) {
      List<String> files = listMap.get(key);
      for (String file : files) {
        LOGGER.debug("fileName {} ", file);
        jobExecutionService.executeJob(file, key);
      }
      jobSize++;
    }
    if (jobSize == keys.size()) {
      processCopyAndDeleteProcessFiles(filesMap, true);
    }
    return BatchStatus.COMPLETED;
  }

  private void processCopyAndDeleteProcessFiles(Map<String, List<String>> filesMap, boolean flag) {
    Set<String> keys = filesMap.keySet();
    for (String key : keys) {
      List<String> files = filesMap.get(key);
      for (String file : files) {
        if (flag) {
          String destFilePath = BatchConstants.DEST_FOLDER;
          destFilePath = destFilePath + key + "/" + getFileNameWithExt(file);
          copyFiles(file, destFilePath);
        }
        deleteFiles(file);
      }
    }
  }

  private void copyFiles(String file, String destFilePath) {
    try {
      LOGGER.debug("Copy input file to destination folder started {} ", file);
      CopyObjectRequest copyObjRequest = new CopyObjectRequest(outboundBucket,
          file,
          outboundBucket, destFilePath);
      s3BatchClient.copyObject(copyObjRequest);
      LOGGER.debug("Copy input file is completed ended {} ", file);
    } catch (Exception e) {
      LOGGER.error("Exception while copying files {} ", ExceptionUtils.getStackTrace(e));
    }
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

  public List<String> splitAndSaveToS3(String key, String fileName, Long bytes) throws IOException {

    InputStream objectData = null;
    byte[] chunkBytes = null;
    S3Object objectPortion = null;
    GetObjectRequest rangeObjectRequest = null;
    int i = 0;
    long baseRange = BatchConstants.BASE_RANGE;
    long startRange = BatchConstants.START_RANGE;
    long endRange = BatchConstants.END_RANGE;
    List<String> fileNames = new ArrayList<>();
    try {
      while (bytes >= endRange - 1) {
        String partFileName = BatchConstants.PART_FILE_NAME;
        LOGGER.debug("Split the input file started");
        rangeObjectRequest = new GetObjectRequest(outboundBucket, fileName);
        rangeObjectRequest.setRange(startRange, endRange);
        objectPortion = s3BatchClient.getObject(rangeObjectRequest);
        objectData = objectPortion.getObjectContent();
        startRange = endRange;
        endRange = endRange + baseRange;
        chunkBytes = objectData.readAllBytes();
        partFileName = partFileName.replace("{0}", key);
        partFileName = partFileName.replace("{1}", getFileName(fileName));
        partFileName = partFileName.replace("{2}", String.valueOf(i));
        s3BatchService.putPartFiles(chunkBytes, partFileName);
        fileNames.add(partFileName);
        i++;
        if (objectPortion != null) {
          objectPortion.close();
        }
        if (objectData != null) {
          objectData.close();
        }
        if (chunkBytes != null) {
          chunkBytes = null;
        }
      }
      if (bytes < endRange - 1) {
        String partFileName = BatchConstants.PART_FILE_NAME;
        rangeObjectRequest = new GetObjectRequest(outboundBucket, fileName);
        rangeObjectRequest.setRange(startRange, bytes);
        objectPortion = s3BatchClient.getObject(rangeObjectRequest);
        objectData = objectPortion.getObjectContent();
        chunkBytes = objectData.readAllBytes();
        partFileName = partFileName.replace("{0}", key);
        partFileName = partFileName.replace("{1}", getFileName(fileName));
        partFileName = partFileName.replace("{2}", String.valueOf(i));
        s3BatchService.putPartFiles(chunkBytes, partFileName);
        fileNames.add(partFileName);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while reading bytes {} ", ExceptionUtils.getStackTrace(e));
    } finally {
      LOGGER.debug("Closing all the resources inside bytes[]");
      if (objectData != null) {
        objectData.close();
        objectData = null;
        chunkBytes = null;
      }
      if (objectPortion != null) {
        objectPortion.close();
      }
      if (rangeObjectRequest != null) {
        rangeObjectRequest = null;
      }
      if (chunkBytes != null) {
        chunkBytes = null;
      }
    }
    return fileNames;
  }

  public String getFileName(String fileName) {
    String[] folders = fileName.split("/");
    String lastFileName = folders[folders.length - 1];
    return lastFileName.replace(".txt", "");
  }

  public String getFileNameWithExt(String fileName) {
    String[] folders = fileName.split("/");
    return folders[folders.length - 1];
  }

  @Async("asyncExecutor")
  public BatchStatus processFiles(Map<String, List<String>> filesMap) {
    Set<String> keys = filesMap.keySet();
    Map<String, List<String>> mapList = new HashMap<>();
    try {
      for (String key : keys) {
        List<String> files = new ArrayList<>();
        List<String> fileList = filesMap.get(key);
        for (String fileName : fileList) {
          long range = readFileMetadata(fileName);
          files.addAll(splitAndSaveToS3(key, fileName, range));
        }
        mapList.put(key, files);
      }
      LOGGER.debug("mapList {} ", mapList);
      LOGGER.debug("filesMap {} ", filesMap);
      importBatches(mapList, filesMap);
    } catch (Exception e) {
      LOGGER.error("Error processing async executor: ", e);
    }
    return null;
  }

  public long readFileMetadata(String key) throws Exception {
    S3Object s3Object = null;
    try {
      s3Object = s3BatchClient.getObject(
          new GetObjectRequest(outboundBucket, key));
      if (null != s3Object) {
        ObjectMetadata objectMetadata;
        objectMetadata = s3Object.getObjectMetadata();
        LOGGER.debug("readFileMetadata {} ", objectMetadata.getContentLength());
        return objectMetadata.getContentLength();
      }
      return 0L;
    } catch (Exception e) {
      LOGGER.error("Exception while reading the FileMetaData {} ",
          org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
    } finally {
      if (s3Object != null) {
        s3Object.close();
      }
    }
    return 0L;
  }
}
