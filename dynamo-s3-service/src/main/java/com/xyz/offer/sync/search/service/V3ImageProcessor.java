package com.xyz.offer.sync.search.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.imageDifference;
import com.xyz.offer.sync.search.util.ImageUtil;

@Component
public class V3ImageProcessor {
  private static final Logger LOGGER = LoggerFactory.getLogger(V3ImageProcessor.class);

  @Autowired
  private ImageUtil imageUtil;

  public ChangeLog compare(SynchronizeReservation currentImageObj, SynchronizeReservation previousImageObj,
                           String currentImage, String previousImage) {
    ChangeLog changeLog = new ChangeLog();
    try {
      List<imageDifference> imageDifferenceList = new ArrayList<>();
      if (imageUtil.validateImages(currentImageObj, previousImageObj)) {
        imageDifferenceList = imageUtil.prepareImageDifference(currentImageObj, previousImageObj, imageDifferenceList, null);
        changeLog.setImageDifferences(imageDifferenceList);
        changeLog.setImage(currentImage);
        changeLog.setPreviousImage(previousImage);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while comparing the V3 images {} ", ExceptionUtils.getStackTrace(e));
      return changeLog;
    }
    return changeLog;
  }
}

