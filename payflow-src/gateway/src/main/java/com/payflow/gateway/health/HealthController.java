package com.payflow.gateway.health;

import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gateway health check. The gateway owns no database, so it reports UP while it can serve requests;
 * downstream-service checks are added with the Gateway module.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final String serviceName;

    public HealthController(@Value("${spring.application.name}") String serviceName) {
        this.serviceName = serviceName;
    }

    @GetMapping
    public HealthResponse health() {
        return new HealthResponse("UP", serviceName, Instant.now(), Map.of());
    }
}
