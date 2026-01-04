package sujan.mcp.server;

import lombok.Data;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;

/**
 * Configuration for the MCP server, loaded from JSON file.
 */
@Data
public class McpServerConfig {
    /**
     * Transport mode (STDIO or HTTP).
     */
    private ServerMode serverMode;
    /**
     * Display name for the server in MCP client UIs.
     */
    private String serverName;
    /**
     * DynamoDB table name storing prompt metadata.
     */
    private String promptsTableName;
    /**
     * Directory for stdout/stderr log files.
     */
    private String logDirectory;
    /**
     * Resource provider configurations.
     */
    private List<ResourceProviderConfig> resourceProviders;


    @Data
    public static class ResourceProviderConfig {
        /**
         * The type of provider (e.g., "file", "s3")
         */
        String type;

        /**
         * Provider-specific configuration parameters
         */
        Map<String, String> params;
    }
}
