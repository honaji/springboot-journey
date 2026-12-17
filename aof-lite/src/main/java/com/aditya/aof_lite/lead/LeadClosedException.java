package com.aditya.aof_lite.lead;

// Thrown when changing the status of a lead that is already OPENED or REJECTED.
public class LeadClosedException extends RuntimeException {

    public LeadClosedException(long id, LeadStatus status) {
        super("Lead " + id + " is already " + status);
    }
}
