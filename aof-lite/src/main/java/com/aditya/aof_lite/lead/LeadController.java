package com.aditya.aof_lite.lead;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    // GET /api/leads            GET /api/leads?status=LEAD&city=pune
    @GetMapping
    public List<LeadResponse> list(@RequestParam(required = false) LeadStatus status,
                                   @RequestParam(required = false) String city) {
        return leadService.findAll(status, city).stream()
                .map(LeadResponse::from)
                .toList();
    }

    // GET /api/leads/1 -> 200, or 404 ProblemDetail from GlobalExceptionHandler
    @GetMapping("/{id}")
    public LeadResponse get(@PathVariable long id) {
        return LeadResponse.from(leadService.getById(id));
    }

    // POST /api/leads -> 201 + Location, or 400 ProblemDetail if @Valid fails
    @PostMapping
    public ResponseEntity<LeadResponse> create(@Valid @RequestBody CreateLeadRequest request) {
        Lead lead = leadService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(lead.id())
                .toUri();
        return ResponseEntity.created(location).body(LeadResponse.from(lead));
    }

    // PUT /api/leads/1 -> 200, or 404 / 400
    @PutMapping("/{id}")
    public LeadResponse update(@PathVariable long id, @Valid @RequestBody CreateLeadRequest request) {
        return LeadResponse.from(leadService.update(id, request));
    }

    // PATCH /api/leads/1/status -> 200, or 404 / 400 / 409 if the lead is closed
    @PatchMapping("/{id}/status")
    public LeadResponse changeStatus(@PathVariable long id, @Valid @RequestBody UpdateStatusRequest request) {
        return LeadResponse.from(leadService.changeStatus(id, request.status()));
    }

    // DELETE /api/leads/1 -> 204, or 404
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        leadService.delete(id);
    }
}
