package travel.tripforge.customer.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import travel.tripforge.customer.web.CustomerRequest;
import travel.tripforge.customer.web.TravellerRequest;

class CustomerServiceTest {

    private final Instant now = Instant.parse("2026-03-01T10:00:00Z");
    private CustomerRepository repository;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        service = new CustomerService(repository, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void putCreatesANewProfile() {
        when(repository.findById("c1")).thenReturn(Optional.empty());

        Customer saved = service.put("c1", request(new TravellerRequest(null, "Ava", "Smith", null, null, null,
                "SELF")));

        assertThat(saved.createdAt()).isEqualTo(now);
        assertThat(saved.updatedAt()).isEqualTo(now);
        assertThat(saved.travellers()).singleElement().satisfies(t -> assertThat(t.id()).isNotBlank());
    }

    @Test
    void putKeepsCreationTimeAndTravellerIds() {
        Instant created = Instant.parse("2025-01-01T00:00:00Z");
        when(repository.findById("c1")).thenReturn(Optional.of(
                new Customer("c1", "A", "B", "a@b.test", null, null, List.of(), created, created)));

        Customer saved = service.put("c1", request(new TravellerRequest("t-7", "Ava", "Smith", null, null, null,
                "SELF")));

        assertThat(saved.createdAt()).isEqualTo(created);
        assertThat(saved.travellers()).extracting(Traveller::id).containsExactly("t-7");
    }

    @Test
    void unknownCustomerThrows() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.travellers("x")).isInstanceOf(CustomerNotFoundException.class);
    }

    private static CustomerRequest request(TravellerRequest traveller) {
        return new CustomerRequest("Ava", "Smith", "ava@example.test", null, null, List.of(traveller));
    }
}
