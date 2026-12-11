package com.aditya.aof_lite.lead;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class LeadService {

    // In-memory "table". ConcurrentHashMap because Tomcat serves requests on many threads.
    private final Map<Long, Lead> leads = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public LeadService() {
        create(new CreateLeadRequest("Asha Patil", "9876543210", "abcde1234f", "Pune"));
        create(new CreateLeadRequest("Rahul Mehta", "8123456789", "PQRSX5678K", "Mumbai"));
    }

    public List<Lead> findAll(LeadStatus status, String city) {
        return leads.values().stream()
                .filter(l -> status == null || l.status() == status)
                .filter(l -> city == null || city.equalsIgnoreCase(l.city()))
                .sorted(Comparator.comparingLong(Lead::id))
                .toList();
    }

    public Optional<Lead> findById(long id) {
        return Optional.ofNullable(leads.get(id));
    }

    public Lead create(CreateLeadRequest req) 
    {
        Lead draft = new Lead(0, req.name(), req.mobile(), req.pan(), req.city(),
                            LeadStatus.LEAD, LocalDate.now());   // throws if invalid
        Lead lead = new Lead(nextId.getAndIncrement(), draft.name(), draft.mobile(),
                            draft.pan(), draft.city(), draft.status(), draft.createdOn());
        leads.put(lead.id(), lead);
        return lead;
    }
}