package travel.tripforge.customer.seed;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import travel.tripforge.customer.profile.Customer;
import travel.tripforge.customer.profile.Preferences;
import travel.tripforge.customer.profile.Traveller;

/**
 * Deterministic test profiles: profile n always has id {@code cust-<n, 6 digits>} and the same
 * content, so every environment (and every replica) loads the same data.
 */
public final class TestProfiles {

    private static final String[] FIRST = {"Amelia", "Oliver", "Isla", "George", "Ava", "Noah", "Mia", "Arthur",
        "Sofia", "Leo", "Emma", "Lucas", "Chloe", "Mateo", "Hannah", "Liam", "Yuki", "Ravi", "Zara", "Omar"};
    private static final String[] LAST = {"Smith", "Jones", "Taylor", "Brown", "Garcia", "Muller", "Rossi",
        "Martin", "Silva", "Kim", "Patel", "Nguyen", "Cohen", "Novak", "Larsen", "Dubois", "Sato", "Khan"};
    private static final String[] CURRENCIES = {"USD", "GBP", "EUR", "CAD", "AUD", "JPY"};
    private static final String[] LANGUAGES = {"en", "en", "en", "fr", "de", "es", "it", "ja"};
    private static final String[] NATIONALITIES = {"US", "GB", "FR", "DE", "ES", "IT", "CA", "AU", "JP", "IN"};
    private static final String[] SEATS = {"WINDOW", "AISLE", "NONE"};
    private static final String[] RELATIONSHIPS = {"SPOUSE", "CHILD", "FRIEND"};

    private TestProfiles() {
    }

    public static String id(int n) {
        return String.format("cust-%06d", n);
    }

    public static Customer profile(int n, Instant now) {
        Random r = new Random(n);
        String first = pick(r, FIRST);
        String last = pick(r, LAST);
        String nationality = pick(r, NATIONALITIES);
        List<Traveller> travellers = new ArrayList<>();
        travellers.add(new Traveller(id(n) + "-t0", first, last, birthDate(r, 18, 80), nationality,
                document(r), "SELF"));
        int extra = r.nextInt(4);
        for (int i = 1; i <= extra; i++) {
            String relationship = pick(r, RELATIONSHIPS);
            int[] ages = "CHILD".equals(relationship) ? new int[] {1, 17} : new int[] {18, 80};
            travellers.add(new Traveller(id(n) + "-t" + i, pick(r, FIRST),
                    "FRIEND".equals(relationship) ? pick(r, LAST) : last,
                    birthDate(r, ages[0], ages[1]), nationality, document(r), relationship));
        }
        String email = (first + "." + last + "." + n + "@example.test").toLowerCase();
        String phone = String.format("+1555%07d", n % 10_000_000);
        Preferences preferences = new Preferences(pick(r, CURRENCIES), pick(r, LANGUAGES), pick(r, SEATS),
                r.nextBoolean());
        return new Customer(id(n), first, last, email, phone, preferences, travellers, now, now);
    }

    private static String pick(Random r, String[] values) {
        return values[r.nextInt(values.length)];
    }

    private static LocalDate birthDate(Random r, int minAge, int maxAge) {
        int age = minAge + r.nextInt(maxAge - minAge + 1);
        return LocalDate.of(2026, 1, 1).minusYears(age).plusDays(r.nextInt(365));
    }

    private static String document(Random r) {
        return String.format("P%08d", r.nextInt(100_000_000));
    }
}
