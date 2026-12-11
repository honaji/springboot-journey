package com.aditya.aof_lite.lead;

import java.time.LocalDate;

public record Lead(long id, String name, String mobile, String pan, String city,
                   LeadStatus status, LocalDate createdOn) {

    public Lead {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        if (mobile == null || !mobile.matches("[6-9]\\d{9}")) {
            throw new IllegalArgumentException("Mobile must be 10 digits starting with 6-9");
        }
        pan = pan == null ? null : pan.toUpperCase();
    }

    public Lead withStatus(LeadStatus newStatus) {
        return new Lead(id, name, mobile, pan, city, newStatus, createdOn);
    }
}