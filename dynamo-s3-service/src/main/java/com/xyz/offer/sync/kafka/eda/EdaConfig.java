package com.xyz.offer.sync.kafka.eda;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.xyz.enterprise.grs.event.v2.reservations.SyncReservationsRequest;

@Configuration
@Profile("!dev")
@ComponentScan("com.xyz.enterprise.eda")
public class EdaConfig {

  @Bean
  Map<String, Class> syncModelTypes() {
    Map<String, Class> syncModelTypes = new HashMap<>();
    syncModelTypes.put("synchronizeReservations", SyncReservationsRequest.class);
    return syncModelTypes;
  }
}
