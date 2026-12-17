package com.aditya.aof_lite.lead;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// The JSON body clients send to POST /api/leads.
// No id, status or createdOn: the server decides those.
public record CreateLeadRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    String name, 
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "[6-9]\\d{9}", message = "Mobile number must be 10 digits")
    String mobile,
    @NotBlank(message = "Pan is required")
    @Pattern(regexp =  "[A-Z]{5}[0-9]{4}[A-Z]",
    flags = Pattern.Flag.CASE_INSENSITIVE,
    message = "Pan must be valid")
    String pan, 
    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City must be at most 50 characters")
    String city) {
}