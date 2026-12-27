package com.prepai.controller;

import com.prepai.service.AiProviderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AiProviderService aiProviderService;

    public HealthController(AiProviderService aiProviderService) {
        this.aiProviderService = aiProviderService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "PrepAI Backend",
                "aiMode", aiProviderService.getActiveMode(),
                "executionMode", "MOCK_SANDBOX",
                "timestamp", Instant.now().toString()
        ));
    }
}
