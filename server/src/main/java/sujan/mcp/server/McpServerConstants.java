package sujan.mcp.server;

/**
 * Constants for the MCP server.
 */
public final class McpServerConstants {
    /** Default server version when not specified in JAR manifest. */
    public static final String DEFAULT_VERSION = "1.0.0";
    /** File name for redirected stdout output. */
    public static final String STDOUT_FILE = "stdout.txt";
    /** File name for redirected stderr output. */
    public static final String STDERR_FILE = "stderr.txt";

    private McpServerConstants() {}
}
