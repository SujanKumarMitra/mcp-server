package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import software.amazon.awssdk.services.s3.S3Client;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.resource.ResourceManager;
import sujan.mcp.resources.provider.CompositeResourceManager;
import sujan.mcp.resources.provider.ResourceManagerProvider;
import sujan.mcp.resources.provider.ResourceManagerProviderRegistry;
import sujan.mcp.resources.provider.S3ResourceManagerProvider;
import sujan.mcp.server.McpServerConfig;
import sujan.mcp.server.constants.ResourceConfigConstants;

public class ResourceModule extends AbstractModule {

    @Provides
    @Singleton
    ResourceManagerProviderRegistry provideResourceProviderRegistry(
        S3Client s3Client,
        PageTokenCodec pageTokenCodec,
        McpServerConfig config
    ) {
        ResourceManagerProviderRegistry registry = new ResourceManagerProviderRegistry();
        
        if (config.getResourceProviders() != null) {
            config.getResourceProviders().forEach(providerConfig -> {
                ResourceManagerProvider provider = createProvider(providerConfig, s3Client, pageTokenCodec);
                registry.register(provider);
            });
        }
        
        return registry;
    }

    @Provides
    @Singleton
    ResourceManager provideResourceManager(
        ResourceManagerProviderRegistry registry,
        PageTokenCodec pageTokenCodec
    ) {
        return new CompositeResourceManager(registry, pageTokenCodec);
    }

    private ResourceManagerProvider createProvider(
        McpServerConfig.ResourceProviderConfig config,
        S3Client s3Client,
        PageTokenCodec pageTokenCodec
    ) {
        return switch (config.getType()) {
            case "s3" -> new S3ResourceManagerProvider(
                s3Client,
                config.getParams().get(ResourceConfigConstants.BUCKET_NAME),
                config.getParams().get(ResourceConfigConstants.KEY_PREFIX),
                pageTokenCodec
            );
            default -> throw new IllegalArgumentException("Unknown provider type: " + config.getType());
        };
    }
}
