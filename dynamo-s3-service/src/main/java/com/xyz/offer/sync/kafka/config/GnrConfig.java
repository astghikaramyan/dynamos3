package com.xyz.offer.sync.kafka.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.xyz.offer.sync.kafka.interceptor.LoggingInterceptor;

@Configuration
@ComponentScan(basePackages = "com.xyz.offer.sync",
    excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.xyz.enterprise.edge.hsps.*"))
public class offerConfig {

  @Value("${default.httpConnection.readTimeout:30000}")
  private int defaultReadTimeout;

  @Value("${default.httpConnection.connectTimeout:30000}")
  private int defaultConnectionTimeout;

  @Primary
  @Bean(name = "offerObjectMapper")
  ObjectMapper offerObjectMapper() {
    return new ObjectMapper()
        .setSerializationInclusion(JsonInclude.Include.NON_NULL)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .registerModule(new JavaTimeModule());
  }

  @Bean
  LoggingInterceptor loggingInterceptor() {
    return new LoggingInterceptor();
  }

  @Bean(name = "offerRestTemplate")
  RestTemplate restTemplate() {
    RestTemplate restTemplate =
        new RestTemplate(clientHttpRequestFactory(defaultReadTimeout, defaultConnectionTimeout));
    restTemplate.getInterceptors().add(loggingInterceptor());
    return restTemplate;
  }

  @Bean(name = "commEsbRestTemplate")
  RestTemplate commEsbrestTemplate() {
    RestTemplate restTemplate =
        new RestTemplate(clientHttpRequestFactory(defaultReadTimeout, defaultConnectionTimeout));
    restTemplate.getInterceptors().add(loggingInterceptor());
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
