
package com.agri.marketplace.controller;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        ComponentHealth database = checkDatabase();
        long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
        Runtime runtime = Runtime.getRuntime();

        boolean healthy = "UP".equals(database.status());
        Map<String, Object> response = Map.of(
                "status", healthy ? "UP" : "DOWN",
                "application", "Agricultural Marketplace API",
                "timestamp", Instant.now().toString(),
                "uptimeSeconds", uptimeSeconds,
                "components", Map.of(
                        "database", Map.of(
                                "status", database.status(),
                                "responseTimeMs", database.responseTimeMs()),
                        "memory", Map.of(
                                "status", "UP",
                                "usedBytes", runtime.totalMemory() - runtime.freeMemory(),
                                "availableBytes", runtime.maxMemory()),
                        "application", Map.of(
                                "status", "UP",
                                "javaVersion", System.getProperty("java.version"))
                )
        );

        HttpStatus status = healthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).header("Cache-Control", "no-store").body(response);
    }

    private ComponentHealth checkDatabase() {
        long startedAt = System.nanoTime();
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            long responseTimeMs = (System.nanoTime() - startedAt) / 1_000_000;
            return new ComponentHealth(valid ? "UP" : "DOWN", responseTimeMs);
        } catch (SQLException | RuntimeException exception) {
            long responseTimeMs = (System.nanoTime() - startedAt) / 1_000_000;
            return new ComponentHealth("DOWN", responseTimeMs);
        }
    }

    private record ComponentHealth(String status, long responseTimeMs) {
    }
}
