package com.zabbixmcp.mcp_server.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.zabbixmcp.mcp_server.error.RpcError;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class JsonRpcResponse<T> {
    private String jsonrpc;
    private T result;
    private RpcError error;
    private int id;

}
