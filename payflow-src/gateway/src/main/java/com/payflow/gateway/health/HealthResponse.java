package com.payflow.gateway.health;

import java.time.Instant;
import java.util.Map;

/** Body of {@code GET /api/v1/health}; same shape as the servlet services. */
public record HealthResponse(String status, String service, Instant timestamp, Map<String, String> checks) {
}
