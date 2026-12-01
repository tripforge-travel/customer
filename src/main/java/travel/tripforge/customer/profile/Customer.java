package travel.tripforge.customer.profile;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customers")
public record Customer(
        @Id String id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Preferences preferences,
        List<Traveller> travellers,
        Instant createdAt,
        Instant updatedAt) {

    public Customer {
        travellers = travellers == null ? List.of() : List.copyOf(travellers);
    }
}
