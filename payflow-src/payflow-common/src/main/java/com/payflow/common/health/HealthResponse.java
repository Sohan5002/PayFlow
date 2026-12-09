package com.payflow.common.health;

import java.time.Instant;
import java.util.Map;

/**
 * Body of {@code GET /api/v1/health}.
 *
 * @param status    overall status; DOWN if any check is DOWN
 * @param service   value of spring.application.name
 * @param timestamp when the check ran
 * @param checks    status per dependency, for example {@code database=UP}
 */
public record HealthResponse(HealthStatus status, String service, Instant timestamp,
                             Map<String, HealthStatus> checks) {
}
