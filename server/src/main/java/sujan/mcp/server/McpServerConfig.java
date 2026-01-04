package sujan.mcp.server;

import lombok.Data;

/**
 * Configuration for the MCP server, loaded from JSON file.
 */
@Data
public class McpServerConfig {
    /** Transport mode (STDIO or HTTP). */
    private ServerMode serverMode;
    /** Display name for the server in MCP client UIs. */
    private String serverName;
    /** DynamoDB table name storing prompt metadata. */
    private String promptsTableName;
    /** Directory for stdout/stderr log files. */
    private String logDirectory;
}
