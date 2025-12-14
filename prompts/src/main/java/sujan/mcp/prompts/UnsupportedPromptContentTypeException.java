package sujan.mcp.prompts;

import sujan.mcp.core.McpException;

/**
 * Exception thrown when an unsupported content type is encountered during prompt processing.
 * Indicates the content type is not recognized by the formatter.
 */
public class UnsupportedPromptContentTypeException extends McpException {
    /**
     * Constructs a new unsupported content type exception.
     * @param message the detail message describing the unsupported type
     */
    public UnsupportedPromptContentTypeException(String message) {
        super(message);
    }
}
