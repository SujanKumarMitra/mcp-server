package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.Role;

@Data
public class PromptMessage {
    @NonNull
    private final Role role;
    @NonNull
    private final PromptContentBlock content;

    public PromptMessage(@NonNull Role role, @NonNull PromptContentBlock content) {
        this.role = role;
        this.content = content;
    }
}
