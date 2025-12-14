package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Defines a parameter that can be passed to a prompt template.
 * Arguments can be required or optional and include descriptive metadata.
 */
@Data
public class PromptArgument {
    /** The unique name of this argument (used in template placeholders) */
    @NonNull
    private final String name;

    /** Whether this argument must be provided when getting the prompt */
    private boolean required;
    /** Optional human-readable title for this argument */
    @Nullable
    private String title;
    /** Optional description explaining the purpose of this argument */
    @Nullable
    private String description;

    /**
     * Constructs a new prompt argument with the specified name.
     * @param name the argument name
     */
    public PromptArgument(@NonNull String name) {
        this.name = name;
    }
}
