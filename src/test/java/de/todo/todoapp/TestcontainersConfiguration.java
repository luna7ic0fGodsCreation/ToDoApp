package de.todo.todoapp;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Startet für die Tests einen echten PostgreSQL-Container (gleiche Version wie in docker-compose.yml).
 * @ServiceConnection sorgt dafür, dass Spring sich automatisch mit diesem Container verbindet.
 * Docker Desktop muss laufen, damit die Tests starten können.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    JdbcDatabaseContainer<?> postgresContainer() {
        return new PostgreSQLContainer("postgres:18");
    }
}
