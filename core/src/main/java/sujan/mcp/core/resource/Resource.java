package sujan.mcp.core.resource;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

/**
 * Represents a resource that can be accessed by MCP clients.
 * Resources provide context and data through unique URIs.
 */
@Data
public class Resource implements MetadataAware {
    /**
     * Unique identifier for the resource (e.g., file:///path/to/file, s3://bucket/key)
     */
    @NonNull
    String uri;
    
    /**
     * Human-readable name of the resource
     */
    @NonNull
    String name;
    
    /**
     * Optional display title for the resource
     */
    @Nullable
    String title;
    
    /**
     * Optional description of the resource
     */
    @Nullable
    String description;
    
    /**
     * Optional MIME type of the resource content
     */
    @Nullable
    String mimeType;
    
    /**
     * Optional size of the resource in bytes
     */
    @Nullable
    Long size;
    
    /**
     * Optional metadata for this resource
     */
    @Nullable
    Metadata metadata;

    /**
     * Constructs a new Resource with required uri and name.
     * @param uri the resource URI
     * @param name the resource name
     */
    public Resource(@NonNull String uri, @NonNull String name) {
        this.uri = uri;
        this.name = name;
    }
}
