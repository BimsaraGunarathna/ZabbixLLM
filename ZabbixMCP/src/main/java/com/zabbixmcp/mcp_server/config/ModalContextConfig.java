package com.zabbixmcp.mcp_server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.IOException;
import java.nio.file.Files;

@Configuration
public class ModalContextConfig {

    private final ResourceLoader resourceLoader;

    @Value("${modal.context.spec.path:classpath:modal-context-spec.json}")
    private String modalContextSpecPath;
    
    public ModalContextConfig(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // Configure CORS for LLM API access
                registry.addMapping("/api/modal/**")
                        .allowedOrigins("*") // In production, restrict this
                        .allowedMethods("GET", "POST", "OPTIONS")
                        .allowedHeaders("*")
                        .maxAge(3600);
            }
        };
    }
    
    /**
     * Expose the Modal Context Protocol specification file as an endpoint
     */
    @Bean
    public RouterFunction<ServerResponse> modalContextSpecRouter() {
        return RouterFunctions
            .route()
            .GET("/api/modal/spec", request -> {
                try {
                    Resource resource = resourceLoader.getResource(modalContextSpecPath);
                    String content = new String(Files.readAllBytes(resource.getFile().toPath()));
                    return ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(content);
                } catch (IOException e) {
                    return ServerResponse.status(500)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\": \"Modal Context specification file not found\"}");
                }
            })
            .build();
    }
}