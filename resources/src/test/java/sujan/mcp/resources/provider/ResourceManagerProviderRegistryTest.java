package sujan.mcp.resources.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ResourceManagerProviderRegistry Tests")
class ResourceManagerProviderRegistryTest {
    private ResourceManagerProviderRegistry registry;
    
    @Mock
    private ResourceManagerProvider fileProvider;
    
    @Mock
    private ResourceManagerProvider s3Provider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        registry = new ResourceManagerProviderRegistry();
        
        when(fileProvider.getScheme()).thenReturn("file");
        when(s3Provider.getScheme()).thenReturn("s3");
    }

    @Test
    @DisplayName("should register and retrieve provider by scheme")
    void testRegisterAndGetProvider() {
        registry.register(fileProvider);
        
        List<ResourceManagerProvider> retrieved = registry.getProviders("file");
        
        assertFalse(retrieved.isEmpty());
        assertEquals(fileProvider, retrieved.get(0));
    }

    @Test
    @DisplayName("should return empty list for unregistered scheme")
    void testGetProviderNotFound() {
        List<ResourceManagerProvider> retrieved = registry.getProviders("unknown");
        
        assertTrue(retrieved.isEmpty());
    }

    @Test
    @DisplayName("should register multiple providers")
    void testRegisterMultipleProviders() {
        registry.register(fileProvider);
        registry.register(s3Provider);
        
        assertEquals(fileProvider, registry.getProviders("file").get(0));
        assertEquals(s3Provider, registry.getProviders("s3").get(0));
    }

    @Test
    @DisplayName("should extract scheme and get provider for valid URI")
    void testGetProviderForUri() throws InvalidResourceURISchemeException {
        registry.register(fileProvider);
        
        ResourceManagerProvider provider = registry.getProviderForUri("file:///path/to/file");
        
        assertEquals(fileProvider, provider);
    }

    @Test
    @DisplayName("should throw exception for unsupported scheme in URI")
    void testGetProviderForUriUnsupportedScheme() {
        registry.register(fileProvider);
        
        assertThrows(InvalidResourceURISchemeException.class, 
            () -> registry.getProviderForUri("unknown://resource"));
    }

    @Test
    @DisplayName("should throw exception for malformed URI without scheme")
    void testGetProviderForUriMalformed() {
        assertThrows(InvalidResourceURISchemeException.class, 
            () -> registry.getProviderForUri("invalid-uri"));
    }

    @Test
    @DisplayName("should throw exception for URI with empty scheme")
    void testGetProviderForUriEmptyScheme() {
        assertThrows(InvalidResourceURISchemeException.class, 
            () -> registry.getProviderForUri("://resource"));
    }

    @Test
    @DisplayName("should handle S3 URI scheme")
    void testGetProviderForS3Uri() throws InvalidResourceURISchemeException {
        registry.register(s3Provider);
        
        ResourceManagerProvider provider = registry.getProviderForUri("s3://bucket/key");
        
        assertEquals(s3Provider, provider);
    }

    @Test
    @DisplayName("should support multiple providers of same scheme")
    void testMultipleProvidersPerScheme() {
        ResourceManagerProvider s3Provider1 = mock(ResourceManagerProvider.class);
        ResourceManagerProvider s3Provider2 = mock(ResourceManagerProvider.class);
        
        when(s3Provider1.getScheme()).thenReturn("s3");
        when(s3Provider2.getScheme()).thenReturn("s3");
        
        registry.register(s3Provider1);
        registry.register(s3Provider2);
        
        List<ResourceManagerProvider> providers = registry.getProviders("s3");
        
        assertEquals(2, providers.size());
        assertTrue(providers.contains(s3Provider1));
        assertTrue(providers.contains(s3Provider2));
    }
}
