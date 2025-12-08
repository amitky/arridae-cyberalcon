package com.cyberalcon.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final DataSource dataSource;
    private final SystemHealthService systemHealthService;

    @Value("${spring.application.name:cyber-alcon-backend}")
    private String appName;

    @Value("${application.version:1.0.0}")
    private String version;

    @Value("${application.description:CyberAlcon Service}")
    private String description;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    public HealthController(DataSource dataSource, SystemHealthService systemHealthService) {
        this.dataSource = dataSource;
        this.systemHealthService = systemHealthService;
    }

    @GetMapping
    public Map<String, Object> getHealthStatus() {
        log.info("Health Check API triggered");

        Map<String, Object> response = new HashMap<>();

        response.put("application", appName);
        response.put("version", version);
        response.put("description", description);
        response.put("environment", activeProfile);
        response.put("timestamp", LocalDateTime.now().toString());

        // DB
        boolean dbUp = isDatabaseConnected();
        response.put("database", dbUp ? "CONNECTED" : "DISCONNECTED");

        // Disk
        response.put("diskSpace", systemHealthService.getDiskSpaceStatus());

        // Memory
        response.put("memory", systemHealthService.getMemoryStatus());

        // CPU
        response.put("cpu", systemHealthService.getCpuStatus());

        // Load balancer readiness
        response.put("status", dbUp ? "UP" : "DEGRADED");

        return response;
    }

    private boolean isDatabaseConnected() {
        try (Connection conn = dataSource.getConnection()) {
            return true;
        } catch (Exception ex) {
            log.error("DB connection failed: {}", ex.getMessage());
            return false;
        }
    }
}
