package sujan.mcp.core.prompt;

import lombok.Getter;
import sujan.mcp.core.McpException;

@Getter
public class MissingPromptArgumentException extends McpException {
    private final String argumentName;
    public MissingPromptArgumentException(String argumentName) {
        super("Required argument missing: " + argumentName);
        this.argumentName = argumentName;
    }
}
