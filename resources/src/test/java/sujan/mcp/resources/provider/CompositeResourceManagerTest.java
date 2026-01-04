package sujan.mcp.resources.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.pagination.BadTokenException;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.ReadResourceRequest;
import sujan.mcp.core.resource.ReadResourceResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.TextResourceContents;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("CompositeResourceManager Tests")
class CompositeResourceManagerTest {
    private CompositeResourceManager manager;
    private ResourceManagerProviderRegistry registry;
    
    @Mock
    private PageTokenCodec pageTokenCodec;
    
    @Mock
    private ResourceManagerProvider fileProvider;
    
    @Mock
    private ResourceManagerProvider s3Provider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        registry = new ResourceManagerProviderRegistry();
        manager = new CompositeResourceManager(registry, pageTokenCodec);
        
        when(fileProvider.getScheme()).thenReturn("file");
        when(s3Provider.getScheme()).thenReturn("s3");
    }

    @Test
    @DisplayName("should aggregate resources from all providers")
    void testListResourcesAggregatesFromAllProviders() throws Exception {
        registry.register(fileProvider);
        registry.register(s3Provider);
        
        Resource fileResource = new Resource("file:///path/to/file", "file.txt");
        Resource s3Resource = new Resource("s3://bucket/key", "object.txt");
        
        ListResourcesResponse fileResponse = new ListResourcesResponse(List.of(fileResource));
        ListResourcesResponse s3Response = new ListResourcesResponse(List.of(s3Resource));
        
        when(fileProvider.listResources(any())).thenReturn(fileResponse);
        when(s3Provider.listResources(any())).thenReturn(s3Response);
        
        ListResourcesRequest request = new ListResourcesRequest();
        ListResourcesResponse response = manager.listResources(request);
        
        assertEquals(2, response.getResources().size());
        assertTrue(response.getResources().stream().anyMatch(r -> r.getUri().startsWith("file://")));
        assertTrue(response.getResources().stream().anyMatch(r -> r.getUri().startsWith("s3://")));
    }

    @Test
    @DisplayName("should handle pagination with cursor")
    void testListResourcesWithPagination() throws Exception {
        registry.register(fileProvider);
        
        Resource resource1 = new Resource("file:///file1", "file1.txt");
        
        ListResourcesResponse firstPage = new ListResourcesResponse(List.of(resource1));
        firstPage.setNextCursor("provider-cursor");
        
        when(fileProvider.listResources(any())).thenReturn(firstPage);
        when(pageTokenCodec.encode(any())).thenReturn("encoded-cursor");
        
        ListResourcesRequest request = new ListResourcesRequest();
        ListResourcesResponse response = manager.listResources(request);
        
        assertEquals(1, response.getResources().size());
        assertEquals("encoded-cursor", response.getNextCursor());
    }

    @Test
    @DisplayName("should throw BadTokenException for invalid provider index")
    void testListResourcesInvalidProviderIndex() throws Exception {
        registry.register(fileProvider);
        
        PageToken token = new PageToken();
        token.putData("index", "invalid");
        token.putData("scheme", "file");
        
        when(pageTokenCodec.decode("bad-cursor")).thenReturn(token);
        
        ListResourcesRequest request = new ListResourcesRequest();
        request.setCursor("bad-cursor");
        
        assertThrows(BadTokenException.class, () -> manager.listResources(request));
    }

    @Test
    @DisplayName("should route read request to correct provider")
    void testReadResourceRoutesToCorrectProvider() throws Exception {
        registry.register(fileProvider);
        registry.register(s3Provider);
        
        TextResourceContents content = new TextResourceContents("file:///path/to/file", "file content");
        ReadResourceResponse response = new ReadResourceResponse(List.of(content));
        
        when(fileProvider.readResource(any())).thenReturn(response);
        
        ReadResourceRequest request = new ReadResourceRequest("file:///path/to/file");
        ReadResourceResponse result = manager.readResource(request);
        
        assertEquals(1, result.getContents().size());
        verify(fileProvider).readResource(any());
        verify(s3Provider, never()).readResource(any());
    }

    @Test
    @DisplayName("should handle multiple providers of same scheme")
    void testMultipleProvidersPerScheme() throws Exception {
        ResourceManagerProvider s3Provider1 = mock(ResourceManagerProvider.class);
        ResourceManagerProvider s3Provider2 = mock(ResourceManagerProvider.class);
        
        when(s3Provider1.getScheme()).thenReturn("s3");
        when(s3Provider2.getScheme()).thenReturn("s3");
        
        registry.register(s3Provider1);
        registry.register(s3Provider2);
        
        Resource resource1 = new Resource("s3://bucket1/key", "object1");
        Resource resource2 = new Resource("s3://bucket2/key", "object2");
        
        ListResourcesResponse response1 = new ListResourcesResponse(List.of(resource1));
        ListResourcesResponse response2 = new ListResourcesResponse(List.of(resource2));
        
        when(s3Provider1.listResources(any())).thenReturn(response1);
        when(s3Provider2.listResources(any())).thenReturn(response2);
        
        ListResourcesRequest request = new ListResourcesRequest();
        ListResourcesResponse result = manager.listResources(request);
        
        assertEquals(2, result.getResources().size());
    }

    @Test
    @DisplayName("should return empty list when no providers registered")
    void testListResourcesNoProviders() throws Exception {
        ListResourcesRequest request = new ListResourcesRequest();
        ListResourcesResponse response = manager.listResources(request);
        
        assertTrue(response.getResources().isEmpty());
        assertNull(response.getNextCursor());
    }
}
