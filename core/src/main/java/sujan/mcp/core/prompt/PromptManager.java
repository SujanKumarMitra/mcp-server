package sujan.mcp.core.prompt;

import sujan.mcp.core.McpException;

public interface PromptManager {
    ListPromptsResponse listPrompts(ListPromptsRequest request) throws McpException;
    GetPromptResponse getPrompt(GetPromptRequest request) throws McpException;
}
