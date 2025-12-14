package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

@Data
public class ListPromptsResponse implements MetadataAware {
    @NonNull
    private final List<Prompt> prompts;

    @Nullable
    private String nextCursor;

    @Nullable
    private Metadata metadata;
}
