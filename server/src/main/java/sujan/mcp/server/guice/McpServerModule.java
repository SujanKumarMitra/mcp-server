package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import sujan.mcp.server.McpServerConfig;

public class McpServerModule extends AbstractModule {

    private final McpServerConfig serverConfig;

    public McpServerModule(McpServerConfig serverConfig) {
        this.serverConfig = serverConfig;
    }

    @Override
    protected void configure() {
        install(new BinderModule(serverConfig));
        install(new AWSModule());
        install(new PaginationModule());
        install(new PromptModule());
        install(new ResourceModule());
    }
}
