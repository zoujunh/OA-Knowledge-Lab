package com.oaknowledgelab.backend.web;

import com.oaknowledgelab.backend.LabApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class LabRouteRegistrationTest {
    @Test
    void actualApplicationRegistersOnlyBootstrapAndErrorRoutes() throws Exception {
        int port;
        try (var temporary = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            port = temporary.getLocalPort();
        }
        try (var app = new SpringApplicationBuilder(LabApplication.class)
                .run("--spring.profiles.active=lab", "--lab.runtime.identity=isolated-lab",
                        "--server.port=" + port, "--spring.main.banner-mode=off")) {
            var mapping = app.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
            var registered = mapping.getHandlerMethods().entrySet().stream()
                    .flatMap(entry -> entry.getKey().getPatternValues().stream())
                    .collect(Collectors.toSet());
            assertEquals(Set.of("/api/lab/v1/health", "/error"), registered);
            assertTrue(mapping.getHandlerMethods().values().stream().allMatch(handler ->
                    handler.getBeanType() == HealthController.class || handler.getBeanType() == LabErrorController.class));
            int actualPort = ((ServletWebServerApplicationContext) app).getWebServer().getPort();
            var client = HttpClient.newHttpClient();
            for (String method : Set.of("POST", "PUT", "PATCH", "DELETE")) {
                var probe = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + actualPort + "/api/lab/v1/health"))
                        .method(method, HttpRequest.BodyPublishers.noBody()).build();
                assertEquals(405, client.send(probe, HttpResponse.BodyHandlers.discarding()).statusCode());
            }
            System.out.println("REGISTERED_MVC_ROUTES " + registered);
        }
    }
}
