package com.xyz.offer.sync.kafka.api.healthcheck;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

@Component
@Endpoint(id = "readiness")
public class ReadinessController {

  @ReadOperation
  public Health health() {
    return new Health.Builder().up().build();
  }
}
