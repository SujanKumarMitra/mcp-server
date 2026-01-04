package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import sujan.mcp.server.McpServerConfig;

public class BinderModule extends AbstractModule {

    private final McpServerConfig serverConfig;

    public BinderModule(McpServerConfig serverConfig) {
        this.serverConfig = serverConfig;
    }

    @Override
    protected void configure() {
        bindConstant()
                .annotatedWith(Names.named(BindingConstants.PROMPTS_TABLE_NAME))
                .to(serverConfig.getPromptsTableName());
    }
}
