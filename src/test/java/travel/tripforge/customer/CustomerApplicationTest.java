package travel.tripforge.customer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import travel.tripforge.customer.seed.TestDataLoader;

/** The context starts without a database (the Mongo client connects lazily); test data is off. */
@SpringBootTest(properties = "customer.seed.enabled=false")
class CustomerApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context.getBeanNamesForType(TestDataLoader.class)).isEmpty();
    }
}
