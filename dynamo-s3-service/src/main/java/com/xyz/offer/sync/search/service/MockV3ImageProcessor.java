package com.xyz.offer.sync.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.search.common.ReservationEnum;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.imageDifference;
import com.xyz.offer.sync.search.util.ImageUtil;
import com.xyz.offer.sync.search.validator.offerV3ImageComparisonResponseValidator;

@Component
public class MockV3ImageProcessor implements Processor {

  private static final Logger LOGGER = LoggerFactory.getLogger(MockV3ImageProcessor.class);
  private static final ReservationEnum versionType = ReservationEnum.V3;

  @Autowired
  private Map<String, SynchronizeReservation> loadV3Mock;
  @Autowired
  private Map<String, String> loadMocks;
  @Autowired
  private ImageUtil imageUtil;
  @Autowired
  private offerV3ImageComparisonResponseValidator validatorV3;

  @Override
  public ReservationEnum getType() {
    return versionType;
  }

  @Override
  public ChangeLog compare(String currentImage, String previousImage) {
    ChangeLog changeLog = new ChangeLog();
    try {
      List<imageDifference> imageDifferenceList = new ArrayList<>();
      SynchronizeReservation currentImgV3 = loadV3Mock.get(currentImage);
      SynchronizeReservation previoiusImgV3 = loadV3Mock.get(previousImage);
      if (imageUtil.validateImages(currentImgV3, previoiusImgV3)) {
        imageDifferenceList = imageUtil.prepareImageDifference(currentImgV3, previoiusImgV3, imageDifferenceList, null);
        changeLog.setImageDifferences(imageDifferenceList);
        changeLog.setImage(loadMocks.get(currentImage));
        changeLog.setPreviousImage(loadMocks.get(previousImage));
      }
    } catch (Exception e) {
      return changeLog;
    }
    return changeLog;
  }
}
