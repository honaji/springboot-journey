package com.aditya.aof_lite.health;

import java.time.Instant;

public record HealthResponse(String status, String app, Instant timestamp) {
}