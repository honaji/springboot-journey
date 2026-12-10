public class LeadNotFoundException extends RuntimeException {
    public LeadNotFoundException(long id) {
        super("Lead " + id + " not found");
    }
}