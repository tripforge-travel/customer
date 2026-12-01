package travel.tripforge.customer.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mongodb.bulk.BulkWriteResult;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import travel.tripforge.customer.profile.Customer;

class TestDataLoaderTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void skipsWhenProfilesExist() {
        MongoTemplate mongo = mock(MongoTemplate.class);
        when(mongo.estimatedCount(Customer.class)).thenReturn(5L);

        new TestDataLoader(mongo, new SeedProperties(true, 10, 4), clock).run(null);

        verify(mongo, never()).bulkOps(BulkOperations.BulkMode.UNORDERED, Customer.class);
    }

    @Test
    void loadsTheConfiguredCountInBatches() {
        MongoTemplate mongo = mock(MongoTemplate.class);
        BulkOperations bulk = mock(BulkOperations.class, RETURNS_SELF);
        BulkWriteResult result = mock(BulkWriteResult.class);
        when(mongo.estimatedCount(Customer.class)).thenReturn(0L);
        when(mongo.bulkOps(BulkOperations.BulkMode.UNORDERED, Customer.class)).thenReturn(bulk);
        when(bulk.execute()).thenReturn(result);

        new TestDataLoader(mongo, new SeedProperties(true, 10, 4), clock).run(null);

        // 10 profiles in batches of 4 -> 3 bulk writes
        verify(bulk, times(3)).insert(anyList());
        verify(bulk, times(3)).execute();
    }

    @Test
    void profilesAreDeterministic() {
        Instant now = clock.instant();
        Customer a = TestProfiles.profile(42, now);
        Customer b = TestProfiles.profile(42, now);

        assertThat(a).isEqualTo(b);
        assertThat(a.id()).isEqualTo("cust-000042");
        assertThat(a.travellers()).isNotEmpty();
        assertThat(a.travellers().get(0).relationship()).isEqualTo("SELF");
        assertThat(List.of(a.email())).allMatch(e -> e.endsWith("@example.test"));
    }
}
