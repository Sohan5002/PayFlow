package com.payflow.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import com.payflow.common.correlation.CorrelationIdFilter;
import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.ErrorResponse;
import com.payflow.common.health.HealthResponse;
import com.payflow.common.health.HealthStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Starts the real application against a throwaway PostgreSQL container (requires Docker). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TransactionServiceApplicationIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void healthEndpointReportsServiceAndDatabaseUp() {
        ResponseEntity<HealthResponse> response =
                restTemplate.getForEntity("/api/v1/health", HealthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst(CorrelationIdFilter.HEADER)).isNotBlank();
        HealthResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.status()).isEqualTo(HealthStatus.UP);
        assertThat(body.service()).isEqualTo("transaction-service");
        assertThat(body.checks()).containsEntry("database", HealthStatus.UP);
    }

    @Test
    void unknownPathReturnsStandardErrorBody() {
        ResponseEntity<ErrorResponse> response =
                restTemplate.getForEntity("/api/v1/does-not-exist", ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        ErrorResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.code()).isEqualTo(ErrorCode.NOT_FOUND);
        assertThat(body.path()).isEqualTo("/api/v1/does-not-exist");
        assertThat(body.correlationId()).isNotBlank();
    }
}
