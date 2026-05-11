package com.xyz.offer.sync.batch.config;

import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableAsync
@Profile("!dev")
@ComponentScan(basePackages = "com.xyz.offer.sync.batch",
    excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.xyz.enterprise.edge.hsps.*"))
public class offerBatchConfig {

  @Value("${default.httpConnection.readTimeout:30000}")
  private int defaultReadTimeout;

  @Value("${default.httpConnection.connectTimeout:30000}")
  private int defaultConnectionTimeout;

  @Bean(name = "asyncExecutor")
  public Executor asyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(1);
    executor.setMaxPoolSize(1);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("AsynchThread-");
    executor.initialize();
    return executor;
  }

  @Bean(name = "offerBatchTemplate")
  RestTemplate restTemplate() {
    RestTemplate restTemplate =
        new RestTemplate(clientHttpRequestFactory(defaultReadTimeout, defaultConnectionTimeout));
    return restTemplate;
  }

  ClientHttpRequestFactory clientHttpRequestFactory(int readTimeout, int connectionTimeout) {
    HttpComponentsClientHttpRequestFactory httpRequestFactory =
        new HttpComponentsClientHttpRequestFactory();
    httpRequestFactory.setConnectTimeout(connectionTimeout);
    httpRequestFactory.setReadTimeout(readTimeout);
    return new BufferingClientHttpRequestFactory(httpRequestFactory);
  }
}
