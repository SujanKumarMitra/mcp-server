package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import sujan.mcp.core.resource.BlobResourceContents;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.ReadResourceRequest;
import sujan.mcp.core.resource.ReadResourceResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.ResourceContents;
import sujan.mcp.core.resource.TextResourceContents;

import java.util.List;

/**
 * Converts domain resource models to MCP schema types.
 */
public final class ResourceAdapter {

    private ResourceAdapter() {}

    public static McpSchema.Resource toMcpResource(Resource resource) {
        return new McpSchema.Resource(
                resource.getUri(),
                resource.getName(),
                resource.getTitle(),
                resource.getDescription(),
                resource.getMimeType(),
                resource.getSize(),
                null,
                MetadataAdapter.toMetaMap(resource.getMetadata())
        );
    }

    public static McpSchema.ListResourcesResult toMcpListResourcesResult(ListResourcesResponse resp) {
        List<McpSchema.Resource> resources = resp.getResources().stream()
                .map(ResourceAdapter::toMcpResource)
                .toList();
        return new McpSchema.ListResourcesResult(resources, resp.getNextCursor(), MetadataAdapter.toMetaMap(resp.getMetadata()));
    }

    public static McpSchema.ReadResourceResult toMcpReadResourceResult(ReadResourceResponse resp) {
        List<McpSchema.ResourceContents> contents = resp.getContents().stream()
                .map(ResourceAdapter::toMcpResourceContents)
                .toList();
        return new McpSchema.ReadResourceResult(contents, MetadataAdapter.toMetaMap(resp.getMetadata()));
    }

    public static ReadResourceRequest toReadResourceRequest(McpSchema.ReadResourceRequest req) {
        return new ReadResourceRequest(req.uri());
    }

    private static McpSchema.ResourceContents toMcpResourceContents(ResourceContents contents) {
        if (contents instanceof TextResourceContents textContents) {
            return new McpSchema.TextResourceContents(
                    textContents.getUri(),
                    textContents.getMimeType(),
                    textContents.getText()
            );
        } else if (contents instanceof BlobResourceContents blobContents) {
            return new McpSchema.BlobResourceContents(
                    blobContents.getUri(),
                    blobContents.getMimeType(),
                    blobContents.getBlob()
            );
        }
        throw new IllegalArgumentException("Unknown resource contents type: " + contents.getClass());
    }
}
