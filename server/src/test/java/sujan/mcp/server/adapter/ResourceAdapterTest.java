package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataValue;
import sujan.mcp.core.metadata.MetadataValueType;
import sujan.mcp.core.resource.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourceAdapterTest {

    @Test
    void toMcpResource_convertsAllFields() {
        Resource resource = new Resource("file:///path/to/file.txt", "file.txt");
        resource.setTitle("File Title");
        resource.setDescription("File Description");
        resource.setMimeType("text/plain");
        resource.setSize(1024L);

        McpSchema.Resource result = ResourceAdapter.toMcpResource(resource);

        assertEquals("file:///path/to/file.txt", result.uri());
        assertEquals("file.txt", result.name());
        assertEquals("File Title", result.title());
        assertEquals("File Description", result.description());
        assertEquals("text/plain", result.mimeType());
        assertEquals(1024L, result.size());
    }

    @Test
    void toMcpResource_convertsWithNullOptionalFields() {
        Resource resource = new Resource("s3://bucket/key", "key");

        McpSchema.Resource result = ResourceAdapter.toMcpResource(resource);

        assertEquals("s3://bucket/key", result.uri());
        assertEquals("key", result.name());
        assertNull(result.title());
        assertNull(result.description());
        assertNull(result.mimeType());
        assertNull(result.size());
    }

    @Test
    void toMcpResource_convertsMetadata() {
        Resource resource = new Resource("file:///doc.md", "doc");
        Metadata metadata = new Metadata();
        metadata.put("author", new MetadataValue(MetadataValueType.STRING, "John Doe"));
        metadata.put("version", new MetadataValue(MetadataValueType.STRING, "1.5"));
        resource.setMetadata(metadata);

        McpSchema.Resource result = ResourceAdapter.toMcpResource(resource);

        assertNotNull(result.meta());
        assertEquals("John Doe", result.meta().get("author"));
        assertEquals("1.5", result.meta().get("version"));
    }

    @Test
    void toMcpListResourcesResult_convertsMultipleResources() {
        Resource resource1 = new Resource("file:///file1.txt", "file1");
        resource1.setMimeType("text/plain");
        
        Resource resource2 = new Resource("s3://bucket/file2.json", "file2");
        resource2.setMimeType("application/json");

        ListResourcesResponse response = new ListResourcesResponse(List.of(resource1, resource2));
        response.setNextCursor("cursor123");

        McpSchema.ListResourcesResult result = ResourceAdapter.toMcpListResourcesResult(response);

        assertEquals(2, result.resources().size());
        assertEquals("file:///file1.txt", result.resources().get(0).uri());
        assertEquals("s3://bucket/file2.json", result.resources().get(1).uri());
        assertEquals("cursor123", result.nextCursor());
    }

    @Test
    void toMcpListResourcesResult_convertsWithoutNextCursor() {
        Resource resource = new Resource("file:///file.txt", "file");
        ListResourcesResponse response = new ListResourcesResponse(List.of(resource));

        McpSchema.ListResourcesResult result = ResourceAdapter.toMcpListResourcesResult(response);

        assertEquals(1, result.resources().size());
        assertNull(result.nextCursor());
    }

    @Test
    void toMcpListResourcesResult_convertsEmptyResourceList() {
        ListResourcesResponse response = new ListResourcesResponse(List.of());

        McpSchema.ListResourcesResult result = ResourceAdapter.toMcpListResourcesResult(response);

        assertTrue(result.resources().isEmpty());
    }

    @Test
    void toMcpListResourcesResult_convertsMetadata() {
        Resource resource = new Resource("file:///file.txt", "file");
        ListResourcesResponse response = new ListResourcesResponse(List.of(resource));
        
        Metadata metadata = new Metadata();
        metadata.put("totalCount", new MetadataValue(MetadataValueType.STRING, "100"));
        response.setMetadata(metadata);

        McpSchema.ListResourcesResult result = ResourceAdapter.toMcpListResourcesResult(response);

        assertNotNull(result.meta());
        assertEquals("100", result.meta().get("totalCount"));
    }

    @Test
    void toMcpReadResourceResult_convertsTextContent() {
        TextResourceContents textContent = new TextResourceContents("file:///file.txt", "Hello World");
        textContent.setMimeType("text/plain");
        
        ReadResourceResponse response = new ReadResourceResponse(List.of(textContent));

        McpSchema.ReadResourceResult result = ResourceAdapter.toMcpReadResourceResult(response);

        assertEquals(1, result.contents().size());
        assertInstanceOf(McpSchema.TextResourceContents.class, result.contents().get(0));
        
        McpSchema.TextResourceContents textResult = (McpSchema.TextResourceContents) result.contents().get(0);
        assertEquals("file:///file.txt", textResult.uri());
        assertEquals("text/plain", textResult.mimeType());
        assertEquals("Hello World", textResult.text());
    }

    @Test
    void toMcpReadResourceResult_convertsBlobContent() {
        BlobResourceContents blobContent = new BlobResourceContents("s3://bucket/image.png", "iVBORw0KGgo=");
        blobContent.setMimeType("image/png");
        
        ReadResourceResponse response = new ReadResourceResponse(List.of(blobContent));

        McpSchema.ReadResourceResult result = ResourceAdapter.toMcpReadResourceResult(response);

        assertEquals(1, result.contents().size());
        assertInstanceOf(McpSchema.BlobResourceContents.class, result.contents().get(0));
        
        McpSchema.BlobResourceContents blobResult = (McpSchema.BlobResourceContents) result.contents().get(0);
        assertEquals("s3://bucket/image.png", blobResult.uri());
        assertEquals("image/png", blobResult.mimeType());
        assertEquals("iVBORw0KGgo=", blobResult.blob());
    }

    @Test
    void toMcpReadResourceResult_convertsMixedContent() {
        TextResourceContents textContent = new TextResourceContents("file:///doc.txt", "Content");
        BlobResourceContents blobContent = new BlobResourceContents("file:///image.png", "base64data");
        
        ReadResourceResponse response = new ReadResourceResponse(List.of(textContent, blobContent));

        McpSchema.ReadResourceResult result = ResourceAdapter.toMcpReadResourceResult(response);

        assertEquals(2, result.contents().size());
        assertInstanceOf(McpSchema.TextResourceContents.class, result.contents().get(0));
        assertInstanceOf(McpSchema.BlobResourceContents.class, result.contents().get(1));
    }

    @Test
    void toMcpReadResourceResult_convertsMetadata() {
        TextResourceContents textContent = new TextResourceContents("file:///file.txt", "Content");
        ReadResourceResponse response = new ReadResourceResponse(List.of(textContent));
        
        Metadata metadata = new Metadata();
        metadata.put("readTime", new MetadataValue(MetadataValueType.STRING, "42ms"));
        response.setMetadata(metadata);

        McpSchema.ReadResourceResult result = ResourceAdapter.toMcpReadResourceResult(response);

        assertNotNull(result.meta());
        assertEquals("42ms", result.meta().get("readTime"));
    }

    @Test
    void toReadResourceRequest_convertsUri() {
        McpSchema.ReadResourceRequest mcpRequest = new McpSchema.ReadResourceRequest("file:///path/to/file.txt");

        ReadResourceRequest result = ResourceAdapter.toReadResourceRequest(mcpRequest);

        assertEquals("file:///path/to/file.txt", result.getUri());
    }

    @Test
    void toReadResourceRequest_convertsS3Uri() {
        McpSchema.ReadResourceRequest mcpRequest = new McpSchema.ReadResourceRequest("s3://my-bucket/my-key");

        ReadResourceRequest result = ResourceAdapter.toReadResourceRequest(mcpRequest);

        assertEquals("s3://my-bucket/my-key", result.getUri());
    }

    @Test
    void toMcpResourceContents_throwsForUnknownType() {
        // Create a mock ResourceContents that is neither Text nor Blob
        ResourceContents unknownContent = new ResourceContents(ResourceContentType.TEXT, "file:///file.txt") {
            // This is a concrete implementation but not Text or Blob
        };

        ReadResourceResponse response = new ReadResourceResponse(List.of(unknownContent));

        assertThrows(IllegalArgumentException.class, () -> 
            ResourceAdapter.toMcpReadResourceResult(response)
        );
    }

    @Test
    void toMcpResource_withAllOptionalFieldsSet() {
        Resource resource = new Resource("file:///complex/path/document.pdf", "document");
        resource.setTitle("Complex Document");
        resource.setDescription("A comprehensive PDF document with multiple sections");
        resource.setMimeType("application/pdf");
        resource.setSize(2048576L);
        
        Metadata metadata = new Metadata();
        metadata.put("author", new MetadataValue(MetadataValueType.STRING, "Jane Smith"));
        metadata.put("pages", new MetadataValue(MetadataValueType.STRING, "150"));
        metadata.put("encrypted", new MetadataValue(MetadataValueType.STRING, "true"));
        resource.setMetadata(metadata);

        McpSchema.Resource result = ResourceAdapter.toMcpResource(resource);

        assertEquals("file:///complex/path/document.pdf", result.uri());
        assertEquals("document", result.name());
        assertEquals("Complex Document", result.title());
        assertEquals("A comprehensive PDF document with multiple sections", result.description());
        assertEquals("application/pdf", result.mimeType());
        assertEquals(2048576L, result.size());
        assertNotNull(result.meta());
        assertEquals("Jane Smith", result.meta().get("author"));
        assertEquals("150", result.meta().get("pages"));
        assertEquals("true", result.meta().get("encrypted"));
    }

    @Test
    void toMcpReadResourceResult_withEmptyContentsList() {
        ReadResourceResponse response = new ReadResourceResponse(List.of());

        McpSchema.ReadResourceResult result = ResourceAdapter.toMcpReadResourceResult(response);

        assertTrue(result.contents().isEmpty());
    }

    @Test
    void toMcpListResourcesResult_withLargeResourceList() {
        List<Resource> resources = new java.util.ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Resource resource = new Resource("file:///file" + i + ".txt", "file" + i);
            resource.setMimeType("text/plain");
            resources.add(resource);
        }

        ListResourcesResponse response = new ListResourcesResponse(resources);
        response.setNextCursor("nextPage");

        McpSchema.ListResourcesResult result = ResourceAdapter.toMcpListResourcesResult(response);

        assertEquals(100, result.resources().size());
        assertEquals("nextPage", result.nextCursor());
    }
}
