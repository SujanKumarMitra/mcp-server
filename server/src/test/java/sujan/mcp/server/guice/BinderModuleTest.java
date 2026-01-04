package sujan.mcp.server.guice;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import org.junit.jupiter.api.Test;
import sujan.mcp.server.McpServerConfig;

import static org.junit.jupiter.api.Assertions.*;

class BinderModuleTest {

    @Test
    void bindsPromptsTableName() {
        McpServerConfig config = new McpServerConfig();
        config.setPromptsTableName("test-prompts-table");

        Injector injector = Guice.createInjector(new BinderModule(config));

        String tableName = injector.getInstance(
                Key.get(String.class, Names.named(BindingConstants.PROMPTS_TABLE_NAME)));

        assertEquals("test-prompts-table", tableName);
    }
}
