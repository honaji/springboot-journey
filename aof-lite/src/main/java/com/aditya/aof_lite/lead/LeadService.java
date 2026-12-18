package com.aditya.aof_lite.lead;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LeadService {

    // In-memory "table". ConcurrentHashMap because Tomcat serves requests on many threads.
    private final Map<Long, Lead> leads = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);
    private static final Logger log = LoggerFactory.getLogger(LeadService.class);


    public LeadService() {
        create(new CreateLeadRequest("Asha Patil", "9876543210", "abcde1234f", "Pune"));
        create(new CreateLeadRequest("Rahul Mehta", "8123456789", "PQRSX5678K", "Mumbai"));
    }

    public List<Lead> findAll(LeadStatus status, String city) {
        log.debug("findAll status={} city={}", status, city);
        
        List<Lead> result = leads.values().stream()
                .filter(l -> status == null || l.status() == status)
                .filter(l -> city == null || city.equalsIgnoreCase(l.city()))
                .sorted(Comparator.comparingLong(Lead::id))
                .toList();
        log.debug("findAll returned {} lead(s)", result.size());
        return result;
    }

    // Like Laravel's findOrFail(): returns the lead or throws (-> 404 via the advice)
    public Lead getById(long id) {
        Lead lead = leads.get(id);
        if (lead == null) {
            log.warn("Lead {} not found", id);
            throw new LeadNotFoundException(id);
        }
        return lead;
    }

    public Lead create(CreateLeadRequest req) {
        Lead lead = new Lead(nextId.getAndIncrement(), req.name().trim(), req.mobile(),
                req.pan(), req.city(), LeadStatus.LEAD, LocalDate.now());
        leads.put(lead.id(), lead);
        log.info("Created lead id={} city={}", lead.id(), lead.city());   // no PAN/mobile in logs

        return lead;
    }

    // PUT: replace the editable fields, keep id/status/createdOn
    public Lead update(long id, CreateLeadRequest req) {
        Lead existing = getById(id);                     // throws -> 404
        Lead updated = new Lead(existing.id(), req.name().trim(), req.mobile(), req.pan(), req.city(),
                existing.status(), existing.createdOn());
        leads.put(id, updated);
        log.info("Updated lead id={} city={}", updated.id(), updated.city());
        return updated;
    }

    // PATCH: change status, but closed leads can't change
    public Lead changeStatus(long id, LeadStatus newStatus) {
        Lead existing = getById(id);                     // throws -> 404
        if (existing.status() == LeadStatus.OPENED || existing.status() == LeadStatus.REJECTED) {
            throw new LeadClosedException(id, existing.status());   // -> 409
        }
        Lead updated = existing.withStatus(newStatus);   // records are immutable, so make a new copy
        leads.put(id, updated);
        log.info("Changed lead id={} status={} -> {}", updated.id(), existing.status(), updated.status());
        return updated;
    }

    public void delete(long id) {
        if (leads.remove(id) == null) {     
            log.warn("lead not found");             // remove() returns the old value, or null
            throw new LeadNotFoundException(id);         // -> 404
        }
    }
}
