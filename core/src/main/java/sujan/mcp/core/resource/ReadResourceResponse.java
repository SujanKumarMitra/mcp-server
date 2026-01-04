package sujan.mcp.core.resource;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

/**
 * Response containing the contents of a read resource.
 */
@Data
public class ReadResourceResponse implements MetadataAware {
    /**
     * List of resource contents (typically one, but can be multiple for different representations)
     */
    @NonNull
    List<ResourceContents> contents;
    
    /**
     * Optional metadata for this response
     */
    @Nullable
    Metadata metadata;

    /**
     * Constructs a new ReadResourceResponse with required contents.
     * @param contents the list of resource contents
     */
    public ReadResourceResponse(@NonNull List<ResourceContents> contents) {
        this.contents = contents;
    }
}
