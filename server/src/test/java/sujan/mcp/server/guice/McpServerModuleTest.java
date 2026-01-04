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
import sujan.mcp.server.McpServerConfig;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class McpServerModuleTest {

    @Mock
    DynamoDbClient dynamoDbClient;

    @Mock
    S3Client s3Client;

    @Test
    void installsAllModulesAndProvidesPromptManager() {
        McpServerConfig config = new McpServerConfig();
        config.setPromptsTableName("test-table");

        Injector injector = Guice.createInjector(
                new TestMcpServerModule(config, dynamoDbClient, s3Client)
        );

        assertNotNull(injector.getInstance(PromptManager.class));
        assertNotNull(injector.getInstance(PageTokenCodec.class));
    }

    /**
     * Test module that overrides AWSModule with mocks.
     */
    private static class TestMcpServerModule extends AbstractModule {
        private final McpServerConfig config;
        private final DynamoDbClient dynamoDbClient;
        private final S3Client s3Client;

        TestMcpServerModule(McpServerConfig config, DynamoDbClient dynamoDbClient, S3Client s3Client) {
            this.config = config;
            this.dynamoDbClient = dynamoDbClient;
            this.s3Client = s3Client;
        }

        @Override
        protected void configure() {
            install(new BinderModule(config));
            bind(DynamoDbClient.class).toInstance(dynamoDbClient);
            bind(S3Client.class).toInstance(s3Client);
            install(new PaginationModule());
            install(new PromptModule());
        }
    }
}
