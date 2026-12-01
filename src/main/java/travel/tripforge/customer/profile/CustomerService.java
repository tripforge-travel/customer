package travel.tripforge.customer.profile;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import travel.tripforge.customer.web.CustomerRequest;
import travel.tripforge.customer.web.TravellerRequest;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final Clock clock;

    public CustomerService(CustomerRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Customer get(String id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public List<Traveller> travellers(String id) {
        return get(id).travellers();
    }

    /** PUT semantics: replaces the profile, or creates it when it does not exist yet. */
    public Customer put(String id, CustomerRequest request) {
        Instant now = clock.instant();
        Instant createdAt = repository.findById(id).map(Customer::createdAt).orElse(now);
        List<Traveller> travellers = request.travellers() == null ? List.of()
                : request.travellers().stream().map(CustomerService::toTraveller).toList();
        Customer customer = new Customer(id, request.firstName(), request.lastName(), request.email(),
                request.phone(), request.preferences(), travellers, createdAt, now);
        return repository.save(customer);
    }

    private static Traveller toTraveller(TravellerRequest t) {
        String id = (t.id() == null || t.id().isBlank()) ? UUID.randomUUID().toString() : t.id();
        return new Traveller(id, t.firstName(), t.lastName(), t.dateOfBirth(), t.nationality(),
                t.documentNumber(), t.relationship());
    }
}
