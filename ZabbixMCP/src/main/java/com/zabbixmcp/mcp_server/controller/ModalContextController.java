package com.zabbixmcp.mcp_server.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zabbixmcp.mcp_server.service.ZabbixClientService;

/**
 * Controller for exposing Zabbix functionality via Modal Context Protocol
 */
@RestController
@RequestMapping("/api/modal")
public class ModalContextController {

    private final ZabbixClientService zabbixClientService;
    private final ObjectMapper objectMapper;
    
    // Store session info for stateful calls
    private final Map<String, String> sessionTokens = new HashMap<>();

    public ModalContextController(ZabbixClientService zabbixClientService, ObjectMapper objectMapper) {
        this.zabbixClientService = zabbixClientService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Endpoint for discovering available functions
     */
    @GetMapping("/functions")
    public ResponseEntity<Object> getFunctions() {
        ObjectNode response = objectMapper.createObjectNode();
        ArrayNode functions = response.putArray("functions");
        
        // Add Zabbix functions that can be called by LLMs
        // functions.add(createFunctionSpec(
        //     "loginToZabbix", 
        //     "Authenticate with Zabbix server",
        //     new String[]{"username", "password", "url"}
        // ));
        
        functions.add(createFunctionSpec(
            "getHosts", 
            "Get list of monitored hosts",
            new String[]{"sessionId"}
        ));
        
        // functions.add(createFunctionSpec(
        //     "getTriggers", 
        //     "Get active triggers/alerts",
        //     new String[]{"sessionId", "hostId", "severity"}
        // ));
        
        functions.add(createFunctionSpec(
            "getItems", 
            "Get monitoring items for a host",
            new String[]{"sessionId", "hostId"}
        ));
        
        return ResponseEntity.ok(response);
    }
    
    private ObjectNode createFunctionSpec(String name, String description, String[] params) {
        ObjectNode func = objectMapper.createObjectNode();
        func.put("name", name);
        func.put("description", description);
        
        ArrayNode parameters = func.putArray("parameters");
        for (String param : params) {
            ObjectNode parameter = objectMapper.createObjectNode();
            parameter.put("name", param);
            parameter.put("required", true);
            parameters.add(parameter);
        }
        
        return func;
    }
    
    /**
     * Endpoint for executing functions via Modal Context Protocol
     */
    @PostMapping("/execute")
    public ResponseEntity<Object> executeFunction(@RequestBody Map<String, Object> request) {
        try {
            String functionName = (String) request.get("function");
            Map<String, Object> parameters = (Map<String, Object>) request.get("parameters");
            
            Object result;
            switch (functionName) {
                case "getHosts":
                    result = handleGetHosts(parameters);
                    break;
                // case "getTriggers":
                //     result = handleGetTriggers(parameters);
                //     break;
                // case "getItems":
                //     result = handleGetItems(parameters);
                //     break;
                default:
                    return ResponseEntity.badRequest().body(Map.of(
                        "error", "Unknown function: " + functionName
                    ));
            }
            
            return ResponseEntity.ok(Map.of("result", result));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    private Object handleGetHosts(Map<String, Object> params) {
        String sessionId = (String) params.get("sessionId");
        String authToken = validateSession(sessionId);
        
        return zabbixClientService.getHosts();
    }
    
    // private Object handleGetTriggers(Map<String, Object> params) {
    //     String sessionId = (String) params.get("sessionId");
    //     String authToken = validateSession(sessionId);
    //     String hostId = (String) params.get("hostId");
    //     String severity = params.get("severity") != null ? 
    //         (String) params.get("severity") : "all";
        
    //     return zabbixClientService.getTriggers(authToken, hostId, severity);
    // }
    
    // private Object handleGetItems(Map<String, Object> params) {
    //     String sessionId = (String) params.get("sessionId");
    //     String authToken = validateSession(sessionId);
    //     String hostId = (String) params.get("hostId");
        
    //     return zabbixClientService.getItems(authToken, hostId);
    // }
    
    private String validateSession(String sessionId) {
        String authToken = sessionTokens.get(sessionId);
        if (authToken == null) {
            throw new RuntimeException("Invalid or expired session. Please log in again.");
        }
        return authToken;
    }
}
