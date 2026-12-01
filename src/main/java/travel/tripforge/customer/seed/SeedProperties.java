package travel.tripforge.customer.seed;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Test data: profiles loaded on first start when the collection is empty. */
@ConfigurationProperties(prefix = "customer.seed")
public record SeedProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("1000") int count,
        @DefaultValue("1000") int batchSize) {
}
