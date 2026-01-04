package sujan.mcp.server;

/**
 * Transport mode for the MCP server.
 */
public enum ServerMode {
    /** Standard I/O transport for local process communication. */
    STDIO,
    /** HTTP transport for remote communication (not yet supported). */
    HTTP
}
