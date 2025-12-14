package sujan.mcp.core;

/**
 * Represents the role of a message sender in a prompt conversation.
 * Aligns with MCP specification for prompt message roles.
 */
public enum Role {
    /** Message from the user/human */
    USER,
    /** Message from the AI assistant */
    ASSISTANT
}
