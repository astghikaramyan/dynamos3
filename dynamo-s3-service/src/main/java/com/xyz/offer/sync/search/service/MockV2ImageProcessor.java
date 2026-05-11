package com.xyz.offer.sync.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.offer.sync.search.common.ReservationEnum;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.model.response.imageDifference;
import com.xyz.offer.sync.search.util.ImageUtil;
import com.xyz.offer.sync.search.validator.offerV2ImageComparisonResponseValidator;

@Component
public class MockV2ImageProcessor implements Processor {

  private static final Logger LOGGER = LoggerFactory.getLogger(MockV2ImageProcessor.class);
  private static final ReservationEnum versionType = ReservationEnum.V2;

  @Autowired
  private Map<String, SyncReservationsRequest> loadV2Mock;
  @Autowired
  private Map<String, String> loadMocks;
  @Autowired
  private ImageUtil imageUtil;
  @Autowired
  private offerV2ImageComparisonResponseValidator validator;

  @Override
  public ReservationEnum getType() {
    return versionType;
  }

  @Override
  public ChangeLog compare(String currentImage, String previousImage) {
    ChangeLog changeLog = new ChangeLog();
    SyncReservationsRequest currentImgV2 = loadV2Mock.get(currentImage);
    SyncReservationsRequest previoiusImgV2 = loadV2Mock.get(previousImage);
    try {
      List<imageDifference> imageDifferenceList = new ArrayList<>();
      if (imageUtil.validateImages(currentImgV2, previoiusImgV2)) {
        imageDifferenceList = imageUtil.prepareImageDifference(currentImgV2, previoiusImgV2, imageDifferenceList, null);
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
