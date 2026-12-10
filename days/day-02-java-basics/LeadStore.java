import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class LeadStore {

    private final List<Lead> leads = new ArrayList<>();

    public void add(Lead lead) {
        leads.add(lead);
    }

    public List<Lead> all() {
        return List.copyOf(leads); // read-only snapshot
    }

    public Optional<Lead> findById(long id) {
        return leads.stream()
                .filter(l -> l.id() == id)
                .findFirst();
    }

    public Lead getById(long id) {
        return findById(id).orElseThrow(() -> new LeadNotFoundException(id));
    }

    public List<Lead> byStatus(LeadStatus status) {
        return leads.stream()
                .filter(l -> l.status() == status)
                .toList();
    }

    public List<Lead> openLeadsInCity(String city) {
        return leads.stream()
                .filter(Lead::isOpen)
                .filter(l -> l.city().equalsIgnoreCase(city))
                .sorted(Comparator.comparing(Lead::createdOn))
                .toList();
    }

    public Map<LeadStatus, Long> countByStatus() {
        return leads.stream()
                .collect(Collectors.groupingBy(Lead::status,
                        () -> new EnumMap<>(LeadStatus.class),
                        Collectors.counting()));
    }
}