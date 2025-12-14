package sujan.mcp.core.prompt;

import sujan.mcp.core.McpException;

/**
 * Core interface for managing prompts in the MCP server.
 * Provides operations to list available prompts and retrieve specific prompts.
 */
public interface PromptManager {
    /**
     * Lists available prompts with optional pagination.
     * 
     * @param request the list request with optional cursor
     * @return response containing prompts and optional next cursor
     * @throws McpException if listing fails
     */
    ListPromptsResponse listPrompts(ListPromptsRequest request) throws McpException;
    
    /**
     * Retrieves a specific prompt with the provided arguments.
     * 
     * @param request the get request with prompt name and arguments
     * @return response containing prompt messages
     * @throws PromptNotFoundException if the prompt does not exist
     * @throws MissingPromptArgumentException if required arguments are not provided
     * @throws McpException if retrieval fails
     */
    GetPromptResponse getPrompt(GetPromptRequest request) throws McpException;
}
