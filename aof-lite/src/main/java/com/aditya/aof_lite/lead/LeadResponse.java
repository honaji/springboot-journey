package com.aditya.aof_lite.lead;

import java.time.LocalDate;

public record LeadResponse(long id, String name, String mobile, String maskedPan,
                           String city, LeadStatus status, LocalDate createdOn) {
    
    public static LeadResponse from(Lead lead) {
        return new LeadResponse(lead.id(), lead.name(), lead.mobile(), mask(lead.pan()),
                lead.city(), lead.status(), lead.createdOn());
    }

    private static String mask(String pan) {
        if (pan == null || pan.length() != 10) {
            return null;
        }
        return "XXXXX" + pan.substring(5);
    }
}
