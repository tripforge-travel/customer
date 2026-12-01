package travel.tripforge.customer.profile;

/** A customer's preferences. Currency is the one prices are shown in. */
public record Preferences(String currency, String language, String seatPreference, Boolean marketingOptIn) {
}
