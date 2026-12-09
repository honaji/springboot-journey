package com.aditya.aof_lite.health;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api")
public class HealthController {
    private final String appName;

    public HealthController(@Value("${spring.application.name}") String appName) {
        this.appName = appName;
    }

    @GetMapping("/health")
    public HealthResponse getHealth() {
        return new HealthResponse("UP", appName, Instant.now());
    }
}
