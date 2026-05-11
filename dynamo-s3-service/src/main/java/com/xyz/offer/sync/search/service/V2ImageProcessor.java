package com.xyz.offer.sync.search.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.imageDifference;
import com.xyz.offer.sync.search.util.ImageUtil;

@Component
public class V2ImageProcessor {
  private static final Logger LOGGER = LoggerFactory.getLogger(V2ImageProcessor.class);

  @Autowired
  private ImageUtil imageUtil;

  public ChangeLog compare(SyncReservationsRequest currentImageObj, SyncReservationsRequest previousImageObj,
                           String currentImage, String prevImage) {
    ChangeLog changeLog = new ChangeLog();
    try {
      List<imageDifference> imageDifferenceList = new ArrayList<>();
      if (imageUtil.validateImages(currentImageObj, previousImageObj)) {
        imageDifferenceList = imageUtil.prepareImageDifference(currentImageObj, previousImageObj, imageDifferenceList, null);
        changeLog.setImageDifferences(imageDifferenceList);
        changeLog.setImage(currentImage);
        changeLog.setPreviousImage(prevImage);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while comparing the V2 images {} ", ExceptionUtils.getStackTrace(e));
      return changeLog;
    }
    return changeLog;
  }
}
