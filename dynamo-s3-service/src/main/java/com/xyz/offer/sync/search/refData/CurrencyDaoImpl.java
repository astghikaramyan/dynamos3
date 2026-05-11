package com.xyz.offer.sync.search.refData;

import java.util.Map;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.logging.xyzLoggerFactory;
import com.xyz.offer.sync.search.service.CurrencyService;

@Component
@Profile("!dev")
@Qualifier("currencyDaoImpl")
public class CurrencyDaoImpl implements CurrencyDao {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(CurrencyDaoImpl.class);

  @Autowired
  private CurrencyService currencyService;

  @Override
  public String getCurrencyConverterValue(Map<String, String> reservationDetails) {
    String currencyRate = null;
    try {
      currencyRate = currencyService.getCurrencyConverterValue(reservationDetails);
    } catch (Exception e) {
      LOGGER.error("Exception while fetching the conversion rate", e);
    }
    return currencyRate;
  }
}
