package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.prompt.PromptManager;
import sujan.mcp.prompts.AWSPromptManager;
import sujan.mcp.server.McpServerConfig;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PromptModuleTest {

    @Mock
    DynamoDbClient dynamoDbClient;

    @Mock
    S3Client s3Client;

    @Test
    void providesPromptManager() {
        McpServerConfig config = new McpServerConfig();
        config.setPromptsTableName("test-table");

        Injector injector = Guice.createInjector(
                new BinderModule(config),
                new PaginationModule(),
                new MockAWSModule(dynamoDbClient, s3Client),
                new PromptModule()
        );

        PromptManager manager = injector.getInstance(PromptManager.class);

        assertNotNull(manager);
        assertInstanceOf(AWSPromptManager.class, manager);
    }

    @Test
    void promptManagerIsSingleton() {
        McpServerConfig config = new McpServerConfig();
        config.setPromptsTableName("test-table");

        Injector injector = Guice.createInjector(
                new BinderModule(config),
                new PaginationModule(),
                new MockAWSModule(dynamoDbClient, s3Client),
                new PromptModule()
        );

        PromptManager first = injector.getInstance(PromptManager.class);
        PromptManager second = injector.getInstance(PromptManager.class);

        assertSame(first, second);
    }

    private static class MockAWSModule extends AbstractModule {
        private final DynamoDbClient dynamoDbClient;
        private final S3Client s3Client;

        MockAWSModule(DynamoDbClient dynamoDbClient, S3Client s3Client) {
            this.dynamoDbClient = dynamoDbClient;
            this.s3Client = s3Client;
        }

        @Override
        protected void configure() {
            bind(DynamoDbClient.class).toInstance(dynamoDbClient);
            bind(S3Client.class).toInstance(s3Client);
        }
    }
}
