package com.zabbixmcp.mcp_server.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zabbixmcp.mcp_server.dto.Host;
import com.zabbixmcp.mcp_server.service.ZabbixClientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/zabbix")
@Tag(name = "Zabbix", description = "Zabbix JSON-RPC proxy endpoints")
public class ZabbixController {
    private final ZabbixClientService client;

    public ZabbixController(ZabbixClientService client) {
        this.client = client;
    }

    @GetMapping("/hosts")
    @Operation(summary = "List all hosts", description = "Calls Zabbix host.get with basic output")
    public List<Host> fetchHosts() {
        return client.getHosts();
    }
}

