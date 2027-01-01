# Fellows MCP Client

Minimal Spring Boot (Java 21+) app that connects to an MCP server using Spring AI's MCP client starter.
It connects to the Fellows MCP server over streamable HTTP and exposes its tools via REST.

## Run
```bash
mvn spring-boot:run   # add -Dspring-boot.run.arguments=--server.port=8099 if 8080 is busy
```
On startup the tools offered by the server are logged.

## Try it
```bash
curl localhost:8080/tools
curl -X POST localhost:8080/tools/unlock_application -H 'Content-Type: application/json' -d '{"unlock_code":"<your code>"}'
```

## Change the MCP server
Edit `src/main/resources/application.yml` (`streamable-http`, `sse` or `stdio` connections).
