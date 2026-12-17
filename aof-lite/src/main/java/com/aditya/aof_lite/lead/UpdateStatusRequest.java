package com.aditya.aof_lite.lead;

import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull(message = "Status is required") LeadStatus status) {
}
