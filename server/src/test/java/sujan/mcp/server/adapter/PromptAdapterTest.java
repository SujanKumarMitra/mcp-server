package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import sujan.mcp.core.Role;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataValue;
import sujan.mcp.core.metadata.MetadataValueType;
import sujan.mcp.core.prompt.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PromptAdapterTest {

    @Test
    void toMcpPrompt_convertsAllFields() {
        PromptArgument arg = new PromptArgument("arg1");
        arg.setRequired(true);
        arg.setTitle("Arg Title");
        arg.setDescription("Arg Desc");

        Prompt prompt = new Prompt("test-prompt");
        prompt.setTitle("Test Title");
        prompt.setDescription("Test Description");
        prompt.setArguments(List.of(arg));

        McpSchema.Prompt result = PromptAdapter.toMcpPrompt(prompt);

        assertEquals("test-prompt", result.name());
        assertEquals("Test Title", result.title());
        assertEquals("Test Description", result.description());
        assertEquals(1, result.arguments().size());
        assertEquals("arg1", result.arguments().get(0).name());
        assertTrue(result.arguments().get(0).required());
    }

    @Test
    void toMcpPrompt_convertsMetadata() {
        Prompt prompt = new Prompt("test-prompt");
        Metadata metadata = new Metadata();
        metadata.put("key1", new MetadataValue(MetadataValueType.STRING, "value1"));
        prompt.setMetadata(metadata);

        McpSchema.Prompt result = PromptAdapter.toMcpPrompt(prompt);

        assertNotNull(result.meta());
        assertEquals("value1", result.meta().get("key1"));
    }

    @Test
    void toGetPromptRequest_convertsNameAndArguments() {
        McpSchema.GetPromptRequest mcpRequest = new McpSchema.GetPromptRequest("my-prompt", Map.of("key", "value"));

        GetPromptRequest result = PromptAdapter.toGetPromptRequest(mcpRequest);

        assertEquals("my-prompt", result.getName());
        assertEquals("value", result.getArguments().get("key"));
    }

    @Test
    void toGetPromptRequest_handlesNullArguments() {
        McpSchema.GetPromptRequest mcpRequest = new McpSchema.GetPromptRequest("my-prompt", null);

        GetPromptRequest result = PromptAdapter.toGetPromptRequest(mcpRequest);

        assertEquals("my-prompt", result.getName());
        assertTrue(result.getArguments().isEmpty());
    }

    @Test
    void toMcpGetPromptResult_convertsResponseWithTextContent() {
        TextPromptContent textContent = new TextPromptContent("Hello world");
        PromptMessage message = new PromptMessage(Role.USER, textContent);

        GetPromptResponse response = new GetPromptResponse(List.of(message));
        response.setDescription("Test description");

        McpSchema.GetPromptResult result = PromptAdapter.toMcpGetPromptResult(response);

        assertEquals("Test description", result.description());
        assertEquals(1, result.messages().size());
        assertEquals(McpSchema.Role.USER, result.messages().get(0).role());
        assertInstanceOf(McpSchema.TextContent.class, result.messages().get(0).content());
    }

    @Test
    void toMcpGetPromptResult_mapsAssistantRole() {
        TextPromptContent textContent = new TextPromptContent("Response");
        PromptMessage message = new PromptMessage(Role.ASSISTANT, textContent);

        GetPromptResponse response = new GetPromptResponse(List.of(message));

        McpSchema.GetPromptResult result = PromptAdapter.toMcpGetPromptResult(response);

        assertEquals(McpSchema.Role.ASSISTANT, result.messages().get(0).role());
    }

    @Test
    void toMcpGetPromptResult_convertsMetadata() {
        TextPromptContent textContent = new TextPromptContent("Hello");
        PromptMessage message = new PromptMessage(Role.USER, textContent);

        GetPromptResponse response = new GetPromptResponse(List.of(message));
        Metadata metadata = new Metadata();
        metadata.put("responseKey", new MetadataValue(MetadataValueType.STRING, "responseValue"));
        response.setMetadata(metadata);

        McpSchema.GetPromptResult result = PromptAdapter.toMcpGetPromptResult(response);

        assertNotNull(result.meta());
        assertEquals("responseValue", result.meta().get("responseKey"));
    }
}
