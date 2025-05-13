package com.zabbixmcp.mcp_server.service;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.zabbixmcp.mcp_server.dto.Host;
import com.zabbixmcp.mcp_server.dto.JsonRpcRequest;
import com.zabbixmcp.mcp_server.dto.JsonRpcResponse;

@Service
public class ZabbixClientService {
    @Value("${zabbix.api.url}")
    private String apiUrl;

    @Value("${zabbix.api.token}")
    private String token;

    private final RestTemplate rest;

    public ZabbixClientService(RestTemplate restTemplate) {
        this.rest = restTemplate;
    }

    public <T, R> R call(String method,
                         T params,
                         ParameterizedTypeReference<JsonRpcResponse<R>> typeRef) {

        // 1) Build the JSON-RPC payload *without* the auth field
        JsonRpcRequest<T> req = new JsonRpcRequest<>();
        req.setJsonrpc("2.0");
        req.setMethod(method);
        req.setParams(params);
        req.setId(1);

        // 2) Create headers matching your curl
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.valueOf("application/json-rpc"));
        headers.setBearerAuth(token);

        // 3) Wrap payload + headers
        HttpEntity<JsonRpcRequest<T>> entity = new HttpEntity<>(req, headers);

        // 4) Dispatch
        ResponseEntity<JsonRpcResponse<R>> resp = rest.exchange(
            apiUrl,
            HttpMethod.POST,
            entity,
            typeRef
        );
        System.out.println("resp");
        System.out.println(resp.getBody().getResult());
        List<Host> hosts = (List<Host>) resp.getBody().getResult();
        for ( Host hs : hosts ) {
            System.out.println(hs.toString());
        }

        System.out.println("entity");
        System.out.println(entity);

        // 5) Handle RPC errors
        if (resp.getBody().getError() != null) {
            String error = resp.getBody().getError().getMessage();
            throw new RuntimeException(resp.getBody().getError().getMessage());
        }

        return resp.getBody().getResult();
    }

    public List<Host> getHosts() {
        Map<String,Object> params = Map.of("output", List.of("hostid","host"));
        ParameterizedTypeReference<JsonRpcResponse<List<Host>>> typeRef =
            new ParameterizedTypeReference<>() {};
        return call("host.get", params, typeRef);
    }
}
