package sujan.mcp.core.prompt;

import lombok.Getter;
import sujan.mcp.core.McpException;

@Getter
public class PromptNotFoundException extends McpException {
    private final String promptName;

    public PromptNotFoundException(String promptName) {
        super("Prompt with name <" + promptName + ">not found");
        this.promptName = promptName;
    }
}
