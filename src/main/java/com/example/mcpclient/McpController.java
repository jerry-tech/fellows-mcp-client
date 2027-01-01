package com.example.mcpclient;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Exposes the tools of the MCP server(s) configured in application.yml over REST.
 * Spring AI auto-configures one McpSyncClient per configured connection.
 */
@RestController
public class McpController implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(McpController.class);

    private final List<McpSyncClient> clients;

    public McpController(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    /** Logs every tool each connected MCP server offers once the app has started. */
    @Override
    public void run(String... args) {
        for (McpSyncClient client : clients) {
            log.info("Connected to MCP server: {}", client.getServerInfo().name());
            client.listTools().tools()
                    .forEach(t -> log.info("  tool: {} - {}", t.name(), t.description()));
        }
    }

    /** GET /tools - lists the tools of all connected MCP servers. */
    @GetMapping("/tools")
    public List<Map<String, Object>> tools() {
        return clients.stream()
                .flatMap(c -> c.listTools().tools().stream())
                .map(t -> Map.<String, Object>of(
                        "name", t.name(),
                        "description", String.valueOf(t.description()),
                        "inputSchema", t.inputSchema()))
                .toList();
    }

    /** POST /tools/{name} - calls the named tool, using the JSON body as its arguments. */
    @PostMapping("/tools/{name}")
    public McpSchema.CallToolResult call(@PathVariable String name,
                                         @RequestBody(required = false) Map<String, Object> arguments) {
        var request = new McpSchema.CallToolRequest(name, arguments == null ? Map.of() : arguments);
        // Route the call to whichever server actually offers this tool
        return clients.stream()
                .filter(c -> c.listTools().tools().stream().anyMatch(t -> t.name().equals(name)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown tool: " + name))
                .callTool(request);
    }
}
