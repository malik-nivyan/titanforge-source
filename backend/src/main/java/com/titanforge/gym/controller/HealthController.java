package com.titanforge.gym.controller;

import javax.sql.DataSource;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/** Readiness only: never returns database identities, versions or exception text. */
@RestController
public class HealthController {
    private final DataSource datasource;
    public HealthController(DataSource datasource) { this.datasource = datasource; }
    @GetMapping("/api/health")
    public ResponseEntity<Map<String,String>> health() {
        boolean ready = false;
        try (var connection = datasource.getConnection()) { ready = connection.isValid(2); }
        catch (java.sql.SQLException ignored) { /* Generic readiness, no sensitive logging. */ }
        return ResponseEntity.status(ready ? 200 : 503).cacheControl(CacheControl.noStore())
                .body(Map.of("status", ready ? "UP" : "DOWN"));
    }
}
