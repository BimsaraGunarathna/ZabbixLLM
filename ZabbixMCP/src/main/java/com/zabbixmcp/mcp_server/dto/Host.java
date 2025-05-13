package com.zabbixmcp.mcp_server.dto;

public class Host {
    private String hostid;
    private String host;

    public String getHostid() {
        return hostid;
    }
    public void setHostid(String hostid) {
        this.hostid = hostid;
    }
    public String getHost() {
        return host;
    }
    public void setHost(String host) {
        this.host = host;
    }

    public String toString() {
        return "Host{" +
                "host='" + host + '\'' +
                "hostid='" + hostid + '\'' +
                '}';
    }
}

