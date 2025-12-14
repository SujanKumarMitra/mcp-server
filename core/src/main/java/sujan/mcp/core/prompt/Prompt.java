package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.List;

@Data
public class Prompt implements MetadataAware {
    @NonNull
    private final String name;

    @Nullable
    private String title;
    @Nullable
    private String description;
    @Nullable
    private List<PromptArgument> arguments;

    @Nullable
    private Metadata metadata;

    public Prompt(@NonNull String name) {
        this.name = name;
    }
}
