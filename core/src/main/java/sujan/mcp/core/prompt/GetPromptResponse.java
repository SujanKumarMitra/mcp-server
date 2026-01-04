package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

/**
 * Response containing the full prompt content with messages.
 */
@Data
public class GetPromptResponse implements MetadataAware {
    /** The list of messages in this prompt */
    @NonNull
    List<PromptMessage> messages;

    /** Optional description of the prompt */
    @Nullable
    String description;

    /** Optional custom metadata */
    @Nullable
    Metadata metadata;
}
