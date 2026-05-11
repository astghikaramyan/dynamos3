package com.xyz.offer.sync.batch.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.socialsignin.spring.data.dynamodb.repository.config.EnableDynamoDBRepositories;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.amazonaws.ClientConfiguration;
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
@Profile("!dev")
@EnableDynamoDBRepositories(basePackages = "com.xyz.offer.sync.batch.dynamoDao",
    dynamoDBMapperConfigRef = "dynamoDBBatchMapperConfig",
    includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
public class offerAWSBatchConfig {
  private static final Logger LOGGER = LoggerFactory.getLogger(offerAWSBatchConfig.class);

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

  @Value("${amazon.aws.s3.maxConnections}")
  private int maxConnections;

  @Bean(name = "amazonBatchDynamoDB")
  public AmazonDynamoDB amazonBatchDynamoDB() {
    AmazonDynamoDB amazonDynamoDB = AmazonDynamoDBClientBuilder.standard()
        .withRegion(Regions.fromName(region))
        .withCredentials(amazonAWSCredentials())
        /*.withClientConfiguration(createDynamoDBClientConfiguration())*/
        .build();

    return amazonDynamoDB;
  }

  public STSAssumeRoleSessionCredentialsProvider amazonAWSCredentials() {
    AWSSecurityTokenService awsSecurityTokenService = AWSSecurityTokenServiceClientBuilder
        .standard()
        .withRegion(Regions.fromName(region))
        .build();

    STSAssumeRoleSessionCredentialsProvider credentials = new STSAssumeRoleSessionCredentialsProvider
        .Builder(roleArn, roleSessionName)
        .withStsClient(awsSecurityTokenService)
        .build();

    return credentials;
  }

  private ClientConfiguration createDynamoDBClientConfiguration() {
    LOGGER.info("maxConnections {} ", maxConnections);
    ClientConfiguration clientConfiguration = new ClientConfiguration()
        .withMaxConnections(maxConnections);
    return clientConfiguration;
  }

  @Bean(name = "s3BatchClient")
  public AmazonS3 s3BatchClient() {

    AmazonS3 amazonS3 = AmazonS3Client.builder().withRegion(Regions.fromName(regionS3))
        .withCredentials(amazonBatchAWSCredentials())
        .withClientConfiguration(createDynamoDBClientConfiguration())
        .build();
    return amazonS3;
  }

  public STSAssumeRoleSessionCredentialsProvider amazonBatchAWSCredentials() {
    AWSSecurityTokenService awsSecurityTokenService = AWSSecurityTokenServiceClientBuilder
        .standard()
        .withRegion(Regions.fromName(region))
        .build();

    STSAssumeRoleSessionCredentialsProvider credentials = new STSAssumeRoleSessionCredentialsProvider
        .Builder(roleArn, roleSessionName)
        .withStsClient(awsSecurityTokenService)
        .build();

    return credentials;
  }

  @Bean
  public DynamoDBMapperConfig dynamoDBBatchMapperConfig(DynamoDBMapperConfig.TableNameOverride tableNameOverrider) {
    DynamoDBMapperConfig.Builder builder = new DynamoDBMapperConfig.Builder();
    builder.withTypeConverterFactory(DynamoDBTypeConverterFactory.standard());
    builder.withTableNameResolver(DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE);
    builder.withTableNameOverride(tableNameOverrider());
    return builder.build();
  }

  public DynamoDBMapperConfig.TableNameOverride tableNameOverrider() {
    return DynamoDBMapperConfig.TableNameOverride.withTableNameReplacement(dynamoDBTableName);
  }

}
