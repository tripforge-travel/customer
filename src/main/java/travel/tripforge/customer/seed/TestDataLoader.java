package travel.tripforge.customer.seed;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.BulkOperationException;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import travel.tripforge.customer.profile.Customer;

/**
 * Loads the test profiles on first start, when the collection is empty. Runs before the
 * application reports ready. Ids are deterministic, so two replicas starting together
 * cannot create duplicates (the second one's inserts hit the unique _id and are ignored).
 */
@Component
@ConditionalOnProperty(prefix = "customer.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TestDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);

    private final MongoTemplate mongo;
    private final SeedProperties props;
    private final Clock clock;

    public TestDataLoader(MongoTemplate mongo, SeedProperties props, Clock clock) {
        this.mongo = mongo;
        this.props = props;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        long existing = mongo.estimatedCount(Customer.class);
        if (existing > 0) {
            log.info("Customer collection has {} profiles; skipping test data", existing);
            return;
        }
        log.info("Loading {} test customer profiles", props.count());
        Instant now = clock.instant();
        int batchSize = Math.max(1, props.batchSize());
        List<Customer> batch = new ArrayList<>(batchSize);
        int loaded = 0;
        for (int n = 1; n <= props.count(); n++) {
            batch.add(TestProfiles.profile(n, now));
            if (batch.size() == batchSize || n == props.count()) {
                loaded += insert(batch);
                batch.clear();
            }
        }
        log.info("Loaded {} test customer profiles", loaded);
    }

    private int insert(List<Customer> batch) {
        try {
            return mongo.bulkOps(BulkOperations.BulkMode.UNORDERED, Customer.class)
                    .insert(batch)
                    .execute()
                    .getInsertedCount();
        } catch (BulkOperationException e) {
            // another replica loaded (some of) this batch already: duplicates are skipped
            return e.getResult().getInsertedCount();
        } catch (DuplicateKeyException e) {
            return 0;
        }
    }
}
