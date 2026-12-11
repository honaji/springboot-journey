package com.aditya.aof_lite.lead;

// The JSON body clients send to POST /api/leads.
// No id, status or createdOn: the server decides those.
public record CreateLeadRequest(String name, String mobile, String pan, String city) {
}