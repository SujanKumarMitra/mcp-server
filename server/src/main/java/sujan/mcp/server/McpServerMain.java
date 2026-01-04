package sujan.mcp.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Guice;
import com.google.inject.Injector;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpServerTransportProvider;
import sujan.mcp.core.prompt.ListPromptsRequest;
import sujan.mcp.core.prompt.ListPromptsResponse;
import sujan.mcp.core.prompt.Prompt;
import sujan.mcp.core.prompt.PromptManager;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.ResourceManager;
import sujan.mcp.server.adapter.ExceptionAdapter;
import sujan.mcp.server.adapter.PromptAdapter;
import sujan.mcp.server.adapter.ResourceAdapter;
import sujan.mcp.server.guice.McpServerModule;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Paths;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilder;
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilderFactory;
import org.apache.logging.log4j.core.config.builder.impl.BuiltConfiguration;

/**
 * Entry point for the MCP server.
 */
public class McpServerMain {

    private final PrintStream stderr;
    private InputStream stdin;
    private PrintStream stdout;

    public McpServerMain(InputStream stdin, PrintStream stdout, PrintStream stderr) {
        this.stdin = stdin;
        this.stdout = stdout;
        this.stderr = stderr;
    }

    public static void main(String[] args) {
        InputStream stdin = System.in;
        PrintStream stdout = System.out;
        PrintStream stderr = System.err;
        System.setIn(InputStream.nullInputStream());
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        System.setErr(new PrintStream(OutputStream.nullOutputStream()));

        new McpServerMain(stdin, stdout, stderr).run(args);
    }

    private void run(String[] args) {
        try {
            McpServerConfig config = loadConfig(args);
            redirectStreams(config);
            configureLogging();
            validateConfig(config);

            Injector injector = Guice.createInjector(new McpServerModule(config));
            McpSyncServer server = createServer(config);
            registerPrompts(server, injector.getInstance(PromptManager.class));
            registerResources(server, injector.getInstance(ResourceManager.class));
            awaitShutdown(server);
        } catch (Exception e) {
            stderr.println("Failed to start server: " + e.getMessage());
            e.printStackTrace(stderr);
            System.exit(1);
        }
    }

    private McpServerConfig loadConfig(String[] args) throws Exception {
        if (args.length < 1) {
            stderr.println("Usage: java -jar server.jar <config.json>");
            System.exit(1);
        }
        return new ObjectMapper().readValue(new File(args[0]), McpServerConfig.class);
    }

    private void validateConfig(McpServerConfig config) {
        if (config.getServerMode() == null) {
            stderr.println("Error: serverMode is required (STDIO or HTTP)");
            System.exit(1);
        }
        if (config.getServerMode() == ServerMode.HTTP) {
            stderr.println("Error: HTTP mode is not yet supported");
            System.exit(1);
        }
        if (config.getPromptsTableName() == null || config.getPromptsTableName().isBlank()) {
            stderr.println("Error: promptsTableName is required");
            System.exit(1);
        }
        if (config.getLogDirectory() == null || config.getLogDirectory().isBlank()) {
            stderr.println("Error: logDirectory is required");
            System.exit(1);
        }
    }

    private void configureLogging() {
        ConfigurationBuilder<BuiltConfiguration> builder = ConfigurationBuilderFactory.newConfigurationBuilder();
        builder.setStatusLevel(Level.ERROR);

        // stdout: DEBUG, INFO (deny WARN+)
        builder.add(builder.newAppender("stdout", "Console")
            .addAttribute("target", "SYSTEM_OUT")
            .add(builder.newFilter("ThresholdFilter", Filter.Result.DENY, Filter.Result.ACCEPT)
                .addAttribute("level", Level.WARN)));

        // stderr: WARN, ERROR, FATAL
        builder.add(builder.newAppender("stderr", "Console")
            .addAttribute("target", "SYSTEM_ERR")
            .add(builder.newFilter("ThresholdFilter", Filter.Result.ACCEPT, Filter.Result.DENY)
                .addAttribute("level", Level.WARN)));

        builder.add(builder.newRootLogger(Level.INFO)
            .add(builder.newAppenderRef("stdout"))
            .add(builder.newAppenderRef("stderr")));

        Configurator.reconfigure(builder.build());
    }

    private void redirectStreams(McpServerConfig config) throws Exception {
        System.setOut(new PrintStream(Paths.get(config.getLogDirectory(), McpServerConstants.STDOUT_FILE).toFile()));
        System.setErr(new PrintStream(Paths.get(config.getLogDirectory(), McpServerConstants.STDERR_FILE).toFile()));
    }

    private McpSyncServer createServer(McpServerConfig config) {
        McpJsonMapper mcpJsonMapper = new JacksonMcpJsonMapper(new ObjectMapper());
        McpServerTransportProvider transportProvider = new StdioServerTransportProvider(
                mcpJsonMapper, stdin, stdout
        );

        return McpServer.sync(transportProvider)
                .serverInfo(config.getServerName(), getVersion())
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .prompts(true)
                        .resources(true, true)
                        .build()
                )
                .build();
    }

    private void registerPrompts(McpSyncServer server, PromptManager promptManager) throws Exception {
        String cursor = null;
        do {
            ListPromptsRequest request = new ListPromptsRequest();
            request.setCursor(cursor);
            ListPromptsResponse response = promptManager.listPrompts(request);

            for (Prompt prompt : response.getPrompts()) {
                server.addPrompt(new McpServerFeatures.SyncPromptSpecification(
                        PromptAdapter.toMcpPrompt(prompt),
                        (ex, req) -> {
                            try {
                                return PromptAdapter.toMcpGetPromptResult(
                                        promptManager.getPrompt(PromptAdapter.toGetPromptRequest(req)));
                            } catch (Exception e) {
                                throw ExceptionAdapter.toMcpError(e);
                            }
                        }
                ));
            }
            cursor = response.getNextCursor();
        } while (cursor != null);
    }

    private void registerResources(McpSyncServer server, ResourceManager resourceManager) throws Exception {
        String cursor = null;
        do {
            ListResourcesRequest request = new ListResourcesRequest();
            request.setCursor(cursor);
            ListResourcesResponse response = resourceManager.listResources(request);

            for (Resource resource : response.getResources()) {
                server.addResource(new McpServerFeatures.SyncResourceSpecification(
                        ResourceAdapter.toMcpResource(resource),
                        (ex, req) -> {
                            try {
                                return ResourceAdapter.toMcpReadResourceResult(
                                        resourceManager.readResource(ResourceAdapter.toReadResourceRequest(req)));
                            } catch (Exception e) {
                                throw ExceptionAdapter.toMcpError(e);
                            }
                        }
                ));
            }
            cursor = response.getNextCursor();
        } while (cursor != null);
    }

    private void awaitShutdown(McpSyncServer server) throws InterruptedException {
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        Thread.currentThread().join();
    }

    private static String getVersion() {
        String version = McpServerMain.class.getPackage().getImplementationVersion();
        return version != null ? version : McpServerConstants.DEFAULT_VERSION;
    }
}
