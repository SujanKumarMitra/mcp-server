package sujan.mcp.core.metadata;

import org.jspecify.annotations.Nullable;

public interface MetadataAware {
    @Nullable
    Metadata getMetadata();
}
