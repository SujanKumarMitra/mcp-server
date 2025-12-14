package sujan.mcp.core.prompt;

import lombok.Data;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

@Data
public class GetPromptResponse implements MetadataAware {
    @NonNull
    List<PromptMessage> messages;

    @Nullable
    String description;

    @Nullable
    Metadata metadata;
}
