package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Data
public class PromptArgument {
    @NonNull
    private final String name;

    private boolean required;
    @Nullable
    private String title;
    @Nullable
    private String description;

    public PromptArgument(@NonNull String name) {
        this.name = name;
    }
}
