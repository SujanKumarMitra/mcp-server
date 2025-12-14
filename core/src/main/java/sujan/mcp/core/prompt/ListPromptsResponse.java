package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

/**
 * Response containing a list of available prompts with optional pagination.
 */
@Data
public class ListPromptsResponse implements MetadataAware {
    /** The list of prompts in this page */
    @NonNull
    private final List<Prompt> prompts;

    /** Optional cursor for fetching the next page (null if no more pages) */
    @Nullable
    private String nextCursor;

    /** Optional custom metadata */
    @Nullable
    private Metadata metadata;
}
