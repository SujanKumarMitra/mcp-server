package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.providers.AwsRegionProvider;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;

public class AWSModule extends AbstractModule {

    @Provides
    @Singleton
    AwsCredentialsProvider provideAwsCredentialsProvider() {
        return DefaultCredentialsProvider.create();
    }

    @Provides
    @Singleton
    AwsRegionProvider provideAwsRegionProvider() {
        return DefaultAwsRegionProviderChain.builder().build();
    }

    @Provides
    @Singleton
    DynamoDbClient provideDynamoDbClient(AwsCredentialsProvider credentialsProvider, AwsRegionProvider regionProvider) {
        return DynamoDbClient.builder()
                .credentialsProvider(credentialsProvider)
                .region(regionProvider.getRegion())
                .build();
    }

    @Provides
    @Singleton
    S3Client provideS3Client(AwsCredentialsProvider credentialsProvider, AwsRegionProvider regionProvider) {
        return S3Client.builder()
                .region(regionProvider.getRegion())
                .credentialsProvider(credentialsProvider)
                .build();
    }
}
