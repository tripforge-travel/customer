package travel.tripforge.customer.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import travel.tripforge.customer.profile.Customer;
import travel.tripforge.customer.profile.CustomerNotFoundException;
import travel.tripforge.customer.profile.CustomerService;
import travel.tripforge.customer.profile.Preferences;
import travel.tripforge.customer.profile.Traveller;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    CustomerService service;

    private static Customer customer() {
        Traveller self = new Traveller("cust-000001-t0", "Ava", "Smith", LocalDate.of(1990, 5, 1), "GB",
                "P12345678", "SELF");
        return new Customer("cust-000001", "Ava", "Smith", "ava@example.test", "+15550000001",
                new Preferences("GBP", "en", "AISLE", false), List.of(self), Instant.EPOCH, Instant.EPOCH);
    }

    @Test
    void getsAProfile() throws Exception {
        when(service.get("cust-000001")).thenReturn(customer());

        mvc.perform(get("/customers/cust-000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("cust-000001"))
                .andExpect(jsonPath("$.email").value("ava@example.test"))
                .andExpect(jsonPath("$.preferences.currency").value("GBP"));
    }

    @Test
    void unknownCustomerIs404() throws Exception {
        when(service.get("nope")).thenThrow(new CustomerNotFoundException("nope"));

        mvc.perform(get("/customers/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Customer nope not found"));
    }

    @Test
    void listsTravellers() throws Exception {
        when(service.travellers("cust-000001")).thenReturn(customer().travellers());

        mvc.perform(get("/customers/cust-000001/travellers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].relationship").value("SELF"))
                .andExpect(jsonPath("$[0].dateOfBirth").value("1990-05-01"));
    }

    @Test
    void putsAProfile() throws Exception {
        when(service.put(eq("cust-000001"), any())).thenReturn(customer());

        mvc.perform(put("/customers/cust-000001").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"Ava","lastName":"Smith","email":"ava@example.test",
                 "preferences":{"currency":"GBP"},
                 "travellers":[{"firstName":"Ava","lastName":"Smith","relationship":"SELF"}]}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("cust-000001"));
    }

    @Test
    void rejectsAnInvalidProfile() throws Exception {
        mvc.perform(put("/customers/cust-000001").contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName":"","lastName":"Smith","email":"not-an-email"}
                """))
                .andExpect(status().isBadRequest());
        verify(service, never()).put(any(), any());
    }
}
