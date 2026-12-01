package travel.tripforge.customer.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import travel.tripforge.customer.profile.Preferences;

/** Body of PUT /customers/{id}: the whole profile. */
public record CustomerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phone,
        Preferences preferences,
        List<@Valid TravellerRequest> travellers) {
}
