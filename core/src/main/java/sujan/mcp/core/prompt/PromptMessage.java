package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.Role;

/**
 * Represents a single message in a prompt conversation.
 * Each message has a role (USER or ASSISTANT) and content.
 */
@Data
public class PromptMessage {
    /** The role of the message sender */
    @NonNull
    private final Role role;
    /** The content of the message */
    @NonNull
    private final PromptContentBlock content;

    /**
     * Constructs a new prompt message.
     * @param role the message role
     * @param content the message content
     */
    public PromptMessage(@NonNull Role role, @NonNull PromptContentBlock content) {
        this.role = role;
        this.content = content;
    }
}
