package com.payflow.common.health;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HealthServiceTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Test
    void reportsUpWhenConnectionIsValid() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(2)).thenReturn(true);

        HealthResponse response = new HealthService(dataSource, "test-service").check();

        assertThat(response.status()).isEqualTo(HealthStatus.UP);
        assertThat(response.service()).isEqualTo("test-service");
        assertThat(response.checks()).containsEntry("database", HealthStatus.UP);
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void reportsDownWhenConnectionIsNotValid() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(2)).thenReturn(false);

        HealthResponse response = new HealthService(dataSource, "test-service").check();

        assertThat(response.status()).isEqualTo(HealthStatus.DOWN);
        assertThat(response.checks()).containsEntry("database", HealthStatus.DOWN);
    }

    @Test
    void reportsDownWhenConnectionCannotBeObtained() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection refused"));

        HealthResponse response = new HealthService(dataSource, "test-service").check();

        assertThat(response.status()).isEqualTo(HealthStatus.DOWN);
        assertThat(response.checks()).containsEntry("database", HealthStatus.DOWN);
    }
}
