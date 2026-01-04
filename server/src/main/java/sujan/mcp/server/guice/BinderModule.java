package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import sujan.mcp.server.McpServerConfig;

public class BinderModule extends AbstractModule {

    private final McpServerConfig serverConfig;

    public BinderModule(McpServerConfig serverConfig) {
        this.serverConfig = serverConfig;
    }

    @Override
    protected void configure() {
        bind(McpServerConfig.class).toInstance(serverConfig);
    }
}
