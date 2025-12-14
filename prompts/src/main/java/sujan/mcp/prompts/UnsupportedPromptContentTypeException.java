package sujan.mcp.prompts;

import sujan.mcp.core.McpException;

public class UnsupportedPromptContentTypeException extends McpException {
    public UnsupportedPromptContentTypeException(String message) {
        super(message);
    }
}
