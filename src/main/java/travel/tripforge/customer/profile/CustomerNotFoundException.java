package travel.tripforge.customer.profile;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String id) {
        super("Customer " + id + " not found");
    }
}
