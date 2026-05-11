
package com.xyz.offer.sync.search.refData;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.logging.xyzLoggerFactory;

@Component
@Profile("!dev")
@Qualifier("currencyDaoCached")
public class CurrencyDaoCached implements CurrencyDao {

  private static final Logger LOGGER = xyzLoggerFactory.getLogger(CurrencyDaoCached.class);
  public static final String CHECK_OUT_DATE = "checkOutDate";
  public static final String PROPERTY_CURRENCY = "propertyCurrency";

  String key = offerConstants.SOURCE + offerConstants.DEST_CURRENCY_CODE + offerConstants.DATE;

  private CurrencyDao currencyDao;
  String currencyRate;
  String dCode = "USD";
  private Cache.ValueWrapper cached;

  @Autowired
  public CurrencyDaoCached(@Qualifier("currencyDaoImpl") CurrencyDao currencyDao) {
    this.currencyDao = currencyDao;
  }

  @Autowired
  CacheManager caffeineCacheManager;

  @PostConstruct
  public void initCache() {
    try {
      updateCache();
      LOGGER.info("initCache hotels.. updating cache");
    } catch (Exception e) {
      LOGGER.error("Error occurred during update hcm hotels cache on startup", e);
    }
  }

  public void updateCache() {
    Map<String, String> reservationDetails = new HashMap<>();
    reservationDetails.put(CHECK_OUT_DATE, "");
    reservationDetails.put(PROPERTY_CURRENCY, "");
    updateCache(reservationDetails);
  }

  private void updateCache(Map<String, String> reservationDetails) {

    try {
      Cache currencyCache = caffeineCacheManager.getCache("currency_cache");

      currencyRate = currencyDao.getCurrencyConverterValue(reservationDetails);
      if ((currencyRate == null)) {
        currencyCache.put(key, "1");
        LOGGER.info("Call to currency service failed. Setting default values.");
      } else {
        currencyCache.put(reservationDetails.get(PROPERTY_CURRENCY) + "USD"
            + reservationDetails.get(CHECK_OUT_DATE), currencyRate);

        LOGGER.info("Put currency Detailes into cache from Currency Service : \n{}", currencyRate);
      }
    } catch (Exception e) {
      LOGGER.error("Exception while updating cache {} ", ExceptionUtils.getStackTrace(e));
    }
  }

  @Override
  public String getCurrencyConverterValue(Map<String, String> reservationDetails) {

    String sCode = reservationDetails.get(PROPERTY_CURRENCY);
    String date = reservationDetails.get(CHECK_OUT_DATE);

    try {
      Cache currencyCache = caffeineCacheManager.getCache("currency_cache");

      String key = sCode + dCode + date;
      cached = currencyCache.get(key);
      if ((cached == null)) {
        updateCache(reservationDetails);
        cached = currencyCache.get(key);
      } else {
        LOGGER.info("Value fetched from cache");

      }
    } catch (Exception e) {
      LOGGER.error("Exception while getting currency convertor value", e);
    }
    return cached.get().toString();
  }
}

