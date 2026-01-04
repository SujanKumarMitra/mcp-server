package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import sujan.mcp.core.Role;
import sujan.mcp.core.prompt.GetPromptRequest;
import sujan.mcp.core.prompt.GetPromptResponse;
import sujan.mcp.core.prompt.Prompt;
import sujan.mcp.core.prompt.PromptMessage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Converts domain prompt models to MCP schema types.
 */
public final class PromptAdapter {

    private PromptAdapter() {}

    private static final Map<Role, McpSchema.Role> ROLE_MAP = Map.of(
            Role.USER, McpSchema.Role.USER,
            Role.ASSISTANT, McpSchema.Role.ASSISTANT
    );

    public static McpSchema.Prompt toMcpPrompt(Prompt prompt) {
        return new McpSchema.Prompt(
                prompt.getName(),
                prompt.getTitle(),
                prompt.getDescription(),
                prompt.getArguments() != null ? prompt.getArguments().stream()
                        .map(arg -> new McpSchema.PromptArgument(
                                arg.getName(), arg.getTitle(), arg.getDescription(), arg.isRequired()))
                        .toList() : null,
                MetadataAdapter.toMetaMap(prompt.getMetadata())
        );
    }

    public static McpSchema.GetPromptResult toMcpGetPromptResult(GetPromptResponse resp) {
        List<McpSchema.PromptMessage> messages = resp.getMessages().stream()
                .map(PromptAdapter::toMcpPromptMessage)
                .toList();
        return new McpSchema.GetPromptResult(resp.getDescription(), messages, MetadataAdapter.toMetaMap(resp.getMetadata()));
    }

    public static GetPromptRequest toGetPromptRequest(McpSchema.GetPromptRequest req) {
        Map<String, String> args = new HashMap<>();
        if (req.arguments() != null) {
            args = req.arguments().entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().toString()));
        }
        return new GetPromptRequest(req.name(), args);
    }

    private static McpSchema.PromptMessage toMcpPromptMessage(PromptMessage msg) {
        return new McpSchema.PromptMessage(
                ROLE_MAP.get(msg.getRole()),
                ContentAdapter.toMcpContent(msg.getContent())
        );
    }
}
