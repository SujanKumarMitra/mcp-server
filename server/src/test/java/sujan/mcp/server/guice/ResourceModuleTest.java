package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.ProvisionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.s3.S3Client;
import sujan.mcp.core.resource.ResourceManager;
import sujan.mcp.resources.provider.CompositeResourceManager;
import sujan.mcp.resources.provider.ResourceManagerProviderRegistry;
import sujan.mcp.resources.provider.S3ResourceManagerProvider;
import sujan.mcp.server.McpServerConfig;
import sujan.mcp.server.constants.ResourceConfigConstants;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ResourceModuleTest {

    @Mock
    S3Client s3Client;

    @Test
    void providesResourceManager() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig s3Config = new McpServerConfig.ResourceProviderConfig();
        s3Config.setType("s3");
        s3Config.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "test-bucket",
            ResourceConfigConstants.KEY_PREFIX, "data/"
        ));
        config.setResourceProviders(List.of(s3Config));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManager manager = injector.getInstance(ResourceManager.class);

        assertNotNull(manager);
        assertInstanceOf(CompositeResourceManager.class, manager);
    }

    @Test
    void resourceManagerIsSingleton() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig s3Config = new McpServerConfig.ResourceProviderConfig();
        s3Config.setType("s3");
        s3Config.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "test-bucket",
            ResourceConfigConstants.KEY_PREFIX, "data/"
        ));
        config.setResourceProviders(List.of(s3Config));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManager first = injector.getInstance(ResourceManager.class);
        ResourceManager second = injector.getInstance(ResourceManager.class);

        assertSame(first, second);
    }

    @Test
    void providesResourceProviderRegistry() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig s3Config = new McpServerConfig.ResourceProviderConfig();
        s3Config.setType("s3");
        s3Config.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "test-bucket",
            ResourceConfigConstants.KEY_PREFIX, "data/"
        ));
        config.setResourceProviders(List.of(s3Config));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManagerProviderRegistry registry = injector.getInstance(ResourceManagerProviderRegistry.class);

        assertNotNull(registry);
    }

    @Test
    void registryIsSingleton() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig s3Config = new McpServerConfig.ResourceProviderConfig();
        s3Config.setType("s3");
        s3Config.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "test-bucket",
            ResourceConfigConstants.KEY_PREFIX, "data/"
        ));
        config.setResourceProviders(List.of(s3Config));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManagerProviderRegistry first = injector.getInstance(ResourceManagerProviderRegistry.class);
        ResourceManagerProviderRegistry second = injector.getInstance(ResourceManagerProviderRegistry.class);

        assertSame(first, second);
    }

    @Test
    void registersS3Provider() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig s3Config = new McpServerConfig.ResourceProviderConfig();
        s3Config.setType("s3");
        s3Config.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "my-bucket",
            ResourceConfigConstants.KEY_PREFIX, "prefix/"
        ));
        config.setResourceProviders(List.of(s3Config));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManagerProviderRegistry registry = injector.getInstance(ResourceManagerProviderRegistry.class);
        var providers = registry.getProviders("s3");

        assertFalse(providers.isEmpty());
        assertInstanceOf(S3ResourceManagerProvider.class, providers.get(0));
    }

    @Test
    void handlesNullResourceProviders() {
        McpServerConfig config = new McpServerConfig();
        config.setResourceProviders(null);

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManager manager = injector.getInstance(ResourceManager.class);

        assertNotNull(manager);
        assertInstanceOf(CompositeResourceManager.class, manager);
    }

    @Test
    void handlesEmptyResourceProviders() {
        McpServerConfig config = new McpServerConfig();
        config.setResourceProviders(List.of());

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManager manager = injector.getInstance(ResourceManager.class);

        assertNotNull(manager);
        assertInstanceOf(CompositeResourceManager.class, manager);
    }

    @Test
    void throwsForUnknownProviderType() {
        McpServerConfig config = new McpServerConfig();
        McpServerConfig.ResourceProviderConfig unknownConfig = new McpServerConfig.ResourceProviderConfig();
        unknownConfig.setType("unknown");
        unknownConfig.setParams(Map.of());
        config.setResourceProviders(List.of(unknownConfig));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        assertThrows(ProvisionException.class, () ->
            injector.getInstance(ResourceManager.class)
        );
    }

    @Test
    void registersMultipleS3Providers() {
        McpServerConfig config = new McpServerConfig();
        
        McpServerConfig.ResourceProviderConfig s3Config1 = new McpServerConfig.ResourceProviderConfig();
        s3Config1.setType("s3");
        s3Config1.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "bucket1",
            ResourceConfigConstants.KEY_PREFIX, "prefix1/"
        ));

        McpServerConfig.ResourceProviderConfig s3Config2 = new McpServerConfig.ResourceProviderConfig();
        s3Config2.setType("s3");
        s3Config2.setParams(Map.of(
            ResourceConfigConstants.BUCKET_NAME, "bucket2",
            ResourceConfigConstants.KEY_PREFIX, "prefix2/"
        ));

        config.setResourceProviders(List.of(s3Config1, s3Config2));

        Injector injector = Guice.createInjector(
            new BinderModule(config),
            new PaginationModule(),
            new MockAWSModule(s3Client),
            new ResourceModule()
        );

        ResourceManagerProviderRegistry registry = injector.getInstance(ResourceManagerProviderRegistry.class);

        assertNotNull(registry);
    }

    private static class MockAWSModule extends AbstractModule {
        private final S3Client s3Client;

        MockAWSModule(S3Client s3Client) {
            this.s3Client = s3Client;
        }

        @Override
        protected void configure() {
            bind(S3Client.class).toInstance(s3Client);
        }
    }
}
