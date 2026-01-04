package sujan.mcp.core.resource;

import lombok.Data;
import org.jspecify.annotations.NonNull;

/**
 * Request to read a specific resource by URI.
 */
@Data
public class ReadResourceRequest {
    /**
     * The URI of the resource to read
     */
    @NonNull
    String uri;

    /**
     * Constructs a new ReadResourceRequest with required URI.
     * @param uri the resource URI
     */
    public ReadResourceRequest(@NonNull String uri) {
        this.uri = uri;
    }
}
