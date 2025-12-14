package sujan.mcp.core.prompt;

import lombok.Getter;
import sujan.mcp.core.McpException;

/**
 * Exception thrown when a requested prompt does not exist.
 * Contains the name of the prompt that was not found.
 */
@Getter
public class PromptNotFoundException extends McpException {
    /** The name of the prompt that was not found */
    private final String promptName;

    /**
     * Constructs a new prompt not found exception.
     * @param promptName the name of the missing prompt
     */
    public PromptNotFoundException(String promptName) {
        super("Prompt with name <" + promptName + ">not found");
        this.promptName = promptName;
    }
}
