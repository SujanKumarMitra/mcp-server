package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.prompt.PromptManager;
import sujan.mcp.prompts.AWSPromptManager;
import sujan.mcp.server.McpServerConfig;

public class PromptModule extends AbstractModule {

    @Provides
    @Singleton
    PromptManager providePromptManager(DynamoDbClient dynamoDbClient,
                                       S3Client s3Client,
                                       PageTokenCodec pageTokenCodec,
                                       McpServerConfig mcpServerConfig) {

        return new AWSPromptManager(dynamoDbClient, s3Client, pageTokenCodec, mcpServerConfig.getPromptsTableName());
    }
}
