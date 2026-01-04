package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpError;
import io.modelcontextprotocol.spec.McpSchema;
import sujan.mcp.core.prompt.MissingPromptArgumentException;
import sujan.mcp.core.prompt.PromptNotFoundException;

/**
 * Converts domain exceptions to MCP JSON-RPC errors.
 */
public final class ExceptionAdapter {

    private ExceptionAdapter() {}

    public static McpError toMcpError(Exception e) {
        if (e instanceof PromptNotFoundException) {
            return McpError.builder(McpSchema.ErrorCodes.RESOURCE_NOT_FOUND)
                    .message(e.getMessage())
                    .build();
        }
        if (e instanceof MissingPromptArgumentException) {
            return McpError.builder(McpSchema.ErrorCodes.INVALID_PARAMS)
                    .message(e.getMessage())
                    .build();
        }
        return McpError.builder(McpSchema.ErrorCodes.INTERNAL_ERROR)
                .message(e.getMessage())
                .build();
    }
}
