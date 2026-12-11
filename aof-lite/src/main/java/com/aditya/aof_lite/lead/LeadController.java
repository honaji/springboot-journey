package com.aditya.aof_lite.lead;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {   // constructor injection
        this.leadService = leadService;
    }

    // GET /api/leads            GET /api/leads?status=LEAD&city=pune
    @GetMapping
    public List<Lead> list(@RequestParam(required = false) LeadStatus status,
                           @RequestParam(required = false) String city) {
        return leadService.findAll(status, city);
    }

    // GET /api/leads/1  -> 200 with the lead, or 404 with an empty body
    @GetMapping("/{id}")
    public ResponseEntity<Lead> get(@PathVariable long id) {
        return leadService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/leads  -> 201 Created + Location header, or 400 on bad input
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateLeadRequest request) {
        try {
            Lead lead = leadService.create(request);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(lead.id())
                    .toUri();
            return ResponseEntity.created(location).body(lead);
        } catch (IllegalArgumentException e) {
            // Temporary: Day 4 replaces this with Bean Validation + @RestControllerAdvice
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}