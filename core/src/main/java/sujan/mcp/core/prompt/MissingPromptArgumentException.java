package sujan.mcp.core.prompt;

import lombok.Getter;
import sujan.mcp.core.McpException;

/**
 * Exception thrown when a required prompt argument is not provided.
 * Can occur during argument validation or template processing.
 */
@Getter
public class MissingPromptArgumentException extends McpException {
    /** The name of the missing argument */
    private final String argumentName;
    
    /**
     * Constructs a new missing prompt argument exception.
     * @param argumentName the name of the required argument that was not provided
     */
    public MissingPromptArgumentException(String argumentName) {
        super("Required argument missing: " + argumentName);
        this.argumentName = argumentName;
    }
}
