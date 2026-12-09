package com.payflow.common.health;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Checks the dependencies a servlet service needs to do its job (currently only PostgreSQL). */
@Service
public class HealthService {

    static final String DATABASE_CHECK = "database";
    private static final int DATABASE_VALIDATION_TIMEOUT_SECONDS = 2;

    private static final Logger log = LoggerFactory.getLogger(HealthService.class);

    private final DataSource dataSource;
    private final String serviceName;

    public HealthService(DataSource dataSource, @Value("${spring.application.name}") String serviceName) {
        this.dataSource = dataSource;
        this.serviceName = serviceName;
    }

    public HealthResponse check() {
        HealthStatus database = checkDatabase();
        return new HealthResponse(database, serviceName, Instant.now(), Map.of(DATABASE_CHECK, database));
    }

    private HealthStatus checkDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(DATABASE_VALIDATION_TIMEOUT_SECONDS) ? HealthStatus.UP : HealthStatus.DOWN;
        } catch (SQLException ex) {
            // The message is logged for operators; it is never returned to the caller.
            log.warn("Database health check failed: {}", ex.getMessage());
            return HealthStatus.DOWN;
        }
    }
}
