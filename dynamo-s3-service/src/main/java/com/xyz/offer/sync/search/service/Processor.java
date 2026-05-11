package com.xyz.offer.sync.search.service;

import com.xyz.offer.sync.search.common.ReservationEnum;
import com.xyz.offer.sync.search.model.response.ChangeLog;

public interface Processor {

  ReservationEnum getType();

  ChangeLog compare(String currentImage, String previousImage);
}
