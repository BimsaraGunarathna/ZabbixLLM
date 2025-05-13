package com.zabbixmcp.mcp_server.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class JsonRpcRequest<T> {

    private String jsonrpc = "2.0";
    private String method;
    private T params;
    private String auth;    // API token
    private int id = 1;
}
