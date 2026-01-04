package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpError;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import sujan.mcp.core.prompt.MissingPromptArgumentException;
import sujan.mcp.core.prompt.PromptNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionAdapterTest {

    @Test
    void promptNotFound_mapsToResourceNotFound() {
        McpError error = ExceptionAdapter.toMcpError(new PromptNotFoundException("my-prompt"));

        assertEquals(McpSchema.ErrorCodes.RESOURCE_NOT_FOUND, error.getJsonRpcError().code());
    }

    @Test
    void missingArgument_mapsToInvalidParams() {
        McpError error = ExceptionAdapter.toMcpError(new MissingPromptArgumentException("name"));

        assertEquals(McpSchema.ErrorCodes.INVALID_PARAMS, error.getJsonRpcError().code());
    }

    @Test
    void otherException_mapsToInternalError() {
        McpError error = ExceptionAdapter.toMcpError(new RuntimeException("something broke"));

        assertEquals(McpSchema.ErrorCodes.INTERNAL_ERROR, error.getJsonRpcError().code());
    }

    @Test
    void preservesExceptionMessage() {
        McpError error = ExceptionAdapter.toMcpError(new PromptNotFoundException("test-prompt"));

        assertTrue(error.getJsonRpcError().message().contains("test-prompt"));
    }
}
