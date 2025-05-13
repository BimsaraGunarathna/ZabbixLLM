package com.zabbixmcp.mcp_server.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.*;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
  info = @Info(
    title       = "Zabbix MCP Proxy API",
    version     = "0.0.1",
    description = "REST endpoints proxying Zabbix JSON-RPC methods",
    contact     = @Contact(name="Bimsara", email="bimsara.gunarathna@gmail.com")
  ),
  servers = @Server(url = "/", description = "Default server URL")
)
public class OpenApiConfig {
  // no extra beans required
}

