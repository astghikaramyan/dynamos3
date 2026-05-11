package com.xyz.offer.sync.kafka.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.socialsignin.spring.data.dynamodb.repository.config.EnableDynamoDBRepositories;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.amazonaws.auth.STSAssumeRoleSessionCredentialsProvider;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverterFactory;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.securitytoken.AWSSecurityTokenService;
import com.amazonaws.services.securitytoken.AWSSecurityTokenServiceClientBuilder;

@Configuration
@EnableDynamoDBRepositories(basePackages = {"com.xyz.offer.sync.kafka.dao", "com.xyz.offer.sync.rolesAndPermission.dao"},
    dynamoDBMapperConfigRef = "dynamoDBMapperConfig",
    includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Profile("!dev")
public class offerAWSConfig {
  private static final Logger LOGGER = LoggerFactory.getLogger(offerAWSConfig.class);

  @Value("${amazon.aws.role.arn}")
  private String roleArn;

  @Value("${amazon.aws.role.sessionname}")
  private String roleSessionName;

  @Value("${offer.dynamodb.tablename}")
  private String dynamoDBTableName;

  @Value("${amazon.aws.region}")
  private String region;

  @Value("${amazon.aws.s3.region}")
  private String regionS3;

  @Primary
  @Bean
  public AmazonDynamoDB amazonDynamoDB() {
    return AmazonDynamoDBClientBuilder.standard()
        .withRegion(Regions.fromName(region))
        .withCredentials(amazonAWSCredentials())
        .build();
  }

  @Bean
  public AmazonS3 s3Client() {

    return AmazonS3Client.builder().withRegion(Regions.fromName(regionS3))
        .withCredentials(amazonAWSCredentials()).build();
  }

  @Bean
  public STSAssumeRoleSessionCredentialsProvider amazonAWSCredentials() {
    AWSSecurityTokenService awsSecurityTokenService = AWSSecurityTokenServiceClientBuilder
        .standard()
        .withRegion(Regions.fromName(region))
        .build();

    return new STSAssumeRoleSessionCredentialsProvider
        .Builder(roleArn, roleSessionName)
        .withStsClient(awsSecurityTokenService)
        .build();
  }

  @Primary
  @Bean
  public DynamoDBMapperConfig dynamoDBMapperConfig(DynamoDBMapperConfig.TableNameOverride tableNameOverrider) {
    DynamoDBMapperConfig.Builder builder = new DynamoDBMapperConfig.Builder();
    builder.withTypeConverterFactory(DynamoDBTypeConverterFactory.standard());
    builder.withTableNameResolver(DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE);
    builder.withTableNameOverride(tableNameOverrider());
    return builder.build();
  }

  @Bean
  public DynamoDBMapperConfig.TableNameOverride tableNameOverrider() {
    return DynamoDBMapperConfig.TableNameOverride.withTableNameReplacement(dynamoDBTableName);
  }
}
