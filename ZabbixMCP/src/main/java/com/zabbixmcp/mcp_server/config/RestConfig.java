package com.zabbixmcp.mcp_server.config;
import java.util.Arrays;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        // Create a converter that supports both application/json and application/json-rpc
        MappingJackson2HttpMessageConverter jsonRpcConverter = new MappingJackson2HttpMessageConverter();
        jsonRpcConverter.setSupportedMediaTypes(
            Arrays.asList(
                MediaType.APPLICATION_JSON,
                MediaType.valueOf("application/json-rpc")
            )
        );

        // Build a RestTemplate that includes this converter
        return builder
            .additionalMessageConverters(jsonRpcConverter)
            .build();
    }
}
