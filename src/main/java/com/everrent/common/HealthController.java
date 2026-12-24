package com.everrent.common;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final SchemaService service;

    HealthController(SchemaService service) { this.service = service; }

    @GetMapping("/api/health")
    public ResponseEntity<SchemaService.Health> health() {
        try {
            var result = service.check();
            return ResponseEntity.status("UP".equals(result.status()) ? 200 : 503).body(result);
        } catch (DataAccessException unavailable) {
            return ResponseEntity.status(503).build();
        }
    }
}
