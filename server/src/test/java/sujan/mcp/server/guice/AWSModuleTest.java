package sujan.mcp.server.guice;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AWSModuleTest {

    private MockedConstruction<DefaultCredentialsProvider> credentialsMock;
    private MockedConstruction<DefaultAwsRegionProviderChain.Builder> regionMock;

    @BeforeEach
    void setUp() {
        credentialsMock = mockConstruction(DefaultCredentialsProvider.class);
        regionMock = mockConstruction(DefaultAwsRegionProviderChain.Builder.class, (mock, ctx) -> {
            when(mock.build()).thenReturn(mock(DefaultAwsRegionProviderChain.class));
        });
    }

    @AfterEach
    void tearDown() {
        credentialsMock.close();
        regionMock.close();
    }

    @Test
    void providesCredentialsProvider() {
        Injector injector = Guice.createInjector(new AWSModule());

        assertNotNull(injector.getInstance(software.amazon.awssdk.auth.credentials.AwsCredentialsProvider.class));
    }

    @Test
    void providesRegionProvider() {
        Injector injector = Guice.createInjector(new AWSModule());

        assertNotNull(injector.getInstance(software.amazon.awssdk.regions.providers.AwsRegionProvider.class));
    }

    @Test
    void credentialsProviderIsSingleton() {
        Injector injector = Guice.createInjector(new AWSModule());

        var first = injector.getInstance(software.amazon.awssdk.auth.credentials.AwsCredentialsProvider.class);
        var second = injector.getInstance(software.amazon.awssdk.auth.credentials.AwsCredentialsProvider.class);

        assertSame(first, second);
    }

    @Test
    void regionProviderIsSingleton() {
        Injector injector = Guice.createInjector(new AWSModule());

        var first = injector.getInstance(software.amazon.awssdk.regions.providers.AwsRegionProvider.class);
        var second = injector.getInstance(software.amazon.awssdk.regions.providers.AwsRegionProvider.class);

        assertSame(first, second);
    }
}
