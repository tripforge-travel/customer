package travel.tripforge.customer.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record TravellerRequest(
        String id,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Past LocalDate dateOfBirth,
        String nationality,
        String documentNumber,
        String relationship) {
}
