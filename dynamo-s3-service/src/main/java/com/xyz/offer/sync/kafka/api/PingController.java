package com.xyz.offer.sync.kafka.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {

  @GetMapping("/ping")
  public String checkApplicationHealth() {
    return "Up!";
  }

}