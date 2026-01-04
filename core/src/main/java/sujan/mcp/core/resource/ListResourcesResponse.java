package sujan.mcp.core.resource;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

/**
 * Response containing a list of resources.
 * Supports pagination via optional next cursor.
 */
@Data
public class ListResourcesResponse implements MetadataAware {
    /**
     * List of resources
     */
    @NonNull
    List<Resource> resources;
    
    /**
     * Optional cursor for pagination to retrieve the next page of results
     */
    @Nullable
    String nextCursor;
    
    /**
     * Optional metadata for this response
     */
    @Nullable
    Metadata metadata;

    /**
     * Constructs a new ListResourcesResponse with required resources.
     * @param resources the list of resources
     */
    public ListResourcesResponse(@NonNull List<Resource> resources) {
        this.resources = resources;
    }
}
