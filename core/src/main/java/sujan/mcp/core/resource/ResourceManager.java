package sujan.mcp.core.resource;

import sujan.mcp.core.McpException;

/**
 * Interface for managing resources.
 * Implementations handle resource listing and reading operations.
 */
public interface ResourceManager {
    /**
     * Lists available resources.
     * @param request the list request with optional cursor for pagination
     * @return the list response with resources and optional next cursor
     * @throws McpException if an error occurs
     */
    ListResourcesResponse listResources(ListResourcesRequest request) throws McpException;

    /**
     * Reads a specific resource by URI.
     * @param request the read request with resource URI
     * @return the read response with resource contents
     * @throws McpException if an error occurs
     */
    ReadResourceResponse readResource(ReadResourceRequest request) throws McpException;
}
