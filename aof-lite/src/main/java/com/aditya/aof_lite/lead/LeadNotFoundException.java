package com.aditya.aof_lite.lead;

public class LeadNotFoundException extends RuntimeException {

    private final long id;

    public LeadNotFoundException(long id) {
        super("Lead " + id + " not found");
        this.id = id;
    }

    public long getId() {
        return id;
    }
}