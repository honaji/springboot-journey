import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        LeadStore store = new LeadStore();
        store.add(new Lead(1, "Asha Patil",  "9876543210", "abcde1234f", "Pune",   LeadStatus.LEAD,         LocalDate.of(2026, 12, 1)));
        store.add(new Lead(2, "Rohan Mehta", "9123456780", "PQRSX5678K", "Mumbai", LeadStatus.KYC_PENDING,  LocalDate.of(2026, 12, 3)));
        store.add(new Lead(3, "Neha Joshi",  "8899776655", "LMNOP4321Z", "Pune",   LeadStatus.OPENED,       LocalDate.of(2026, 11, 28)));
        store.add(new Lead(4, "Vikram Rao",  "7012345678", "QWERT9876Y", "pune",   LeadStatus.KYC_VERIFIED, LocalDate.of(2026, 11, 30)));

        System.out.println("All leads: " + store.all().size());
        System.out.println("KYC pending: " + store.byStatus(LeadStatus.KYC_PENDING));

        System.out.println("Open leads in Pune (oldest first):");
        store.openLeadsInCity("Pune").forEach(l ->
                System.out.println("  " + l.id() + " " + l.name() + " " + l.status() + " " + l.createdOn()));

        System.out.println("Count by status: " + store.countByStatus());
        System.out.println("PAN normalised: " + store.getById(1).pan());

        // Optional: no null checks needed
        String name99 = store.findById(99).map(Lead::name).orElse("(none)");
        System.out.println("Lead 99: " + name99);

        // Immutability: withStatus returns a NEW record
        Lead asha = store.getById(1);
        Lead ashaPending = asha.withStatus(LeadStatus.KYC_PENDING);
        System.out.println("Original: " + asha.status() + ", copy: " + ashaPending.status());
        System.out.println("Records compare by value: "
                + asha.equals(new Lead(1, "Asha Patil", "9876543210", "ABCDE1234F", "Pune", LeadStatus.LEAD, LocalDate.of(2026, 12, 1))));

        // Exceptions
        try {
            store.getById(42);
        } catch (LeadNotFoundException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            new Lead(5, "Bad Mobile", "12345", null, "Delhi", LeadStatus.LEAD, LocalDate.now());
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}