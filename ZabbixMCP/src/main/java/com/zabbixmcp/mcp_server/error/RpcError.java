package com.zabbixmcp.mcp_server.error;

import lombok.Data;

@Data
public class RpcError {
    private int code;
    private String message;
    private String data;
}
