package sujan.mcp.core.metadata;

import org.jspecify.annotations.Nullable;

/**
 * Interface for objects that can carry optional metadata.
 * Implemented by prompts, responses, and content blocks.
 */
public interface MetadataAware {
    /**
     * Returns the metadata associated with this object.
     * @return the metadata, or null if no metadata is attached
     */
    @Nullable
    Metadata getMetadata();
}
