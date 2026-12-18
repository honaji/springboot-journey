package com.aditya.aof_lite.lead;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LeadService {

    private static final Logger log = LoggerFactory.getLogger(LeadService.class);

    // In-memory "table". ConcurrentHashMap because Tomcat serves requests on many threads.
    private final Map<Long, Lead> leads = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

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

    public Optional<Lead> findById(long id) {
        Optional<Lead> lead = Optional.ofNullable(leads.get(id));
        if (lead.isEmpty()) {
            log.warn("Lead {} not found", id);
        }
        return lead;
    }

    public Lead create(CreateLeadRequest req) {
        Lead draft = new Lead(0, req.name(), req.mobile(), req.pan(), req.city(),
                LeadStatus.LEAD, LocalDate.now());   // throws if invalid
        Lead lead = new Lead(nextId.getAndIncrement(), draft.name(), draft.mobile(),
                draft.pan(), draft.city(), draft.status(), draft.createdOn());
        leads.put(lead.id(), lead);
        log.info("Created lead id={} city={}", lead.id(), lead.city());   // no PAN/mobile in logs
        return lead;
    }
}