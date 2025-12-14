package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

/**
 * Represents prompt metadata including name, description, and arguments.
 * Returned by list operations to provide an overview of available prompts.
 */
@Data
public class Prompt implements MetadataAware {
    /** The unique name of this prompt */
    @NonNull
    private final String name;

    /** Optional human-readable title */
    @Nullable
    private String title;
    /** Optional description of the prompt's purpose */
    @Nullable
    private String description;
    /** Optional list of arguments this prompt accepts */
    @Nullable
    private List<PromptArgument> arguments;

    /** Optional custom metadata */
    @Nullable
    private Metadata metadata;

    /**
     * Constructs a new prompt with the specified name.
     * @param name the unique prompt name
     */
    public Prompt(@NonNull String name) {
        this.name = name;
    }
}
