package travel.tripforge.customer.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import travel.tripforge.customer.profile.Customer;
import travel.tripforge.customer.profile.CustomerService;
import travel.tripforge.customer.profile.Traveller;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Customer get(@PathVariable String id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public Customer put(@PathVariable String id, @Valid @RequestBody CustomerRequest request) {
        return service.put(id, request);
    }

    @GetMapping("/{id}/travellers")
    public List<Traveller> travellers(@PathVariable String id) {
        return service.travellers(id);
    }
}
