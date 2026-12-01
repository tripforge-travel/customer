package travel.tripforge.customer.profile;

import java.time.LocalDate;

/** A saved traveller on a customer's profile (the account holder is saved with relationship SELF). */
public record Traveller(
        String id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String nationality,
        String documentNumber,
        String relationship) {
}
