package com.xyz.offer.sync.search.dao;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;
import com.xyz.enterprise.grs.event.v3.reservations.SynchronizeReservation;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.model.response.ChangeLog;
import com.xyz.offer.sync.search.service.V2ImageProcessor;
import com.xyz.offer.sync.search.service.V3ImageProcessor;

@Component
public class offerChangeLogDAO {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(offerMockDAO.class);

  @Autowired
  private V2ImageProcessor v2ImageProcessor;

  @Autowired
  private V3ImageProcessor v3ImageProcessor;

  public ChangeLog compareV2Images(SyncReservationsRequest currentImageObj, SyncReservationsRequest previousImageObj,
                                   String currentImage, String previousImage) {
    return v2ImageProcessor.compare(currentImageObj, previousImageObj, currentImage, previousImage);
  }

  public ChangeLog compareV3Images(SynchronizeReservation currentImageObj, SynchronizeReservation previousImageObj,
                                   String currentImage, String previousImage) {
    return v3ImageProcessor.compare(currentImageObj, previousImageObj, currentImage, previousImage);
  }
}
