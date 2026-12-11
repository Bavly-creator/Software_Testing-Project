package utils;

/** Generates unique account details so every run can register a brand-new demo account. */
public final class TestData {
    private TestData() {
    }

    public record Account(String firstName, String lastName, String email, String phone, String password) {
    }

    public static Account newAccount() {
        String stamp = String.valueOf(System.currentTimeMillis());
        String last6 = stamp.substring(stamp.length() - 6);
        String last9 = stamp.substring(stamp.length() - 9);
        return new Account(
                "Automation",
                "Tester",
                "qa.auto." + stamp + "@example.com",
                "2" + last9,                 // 10 digits, digits only
                "Autom@te" + last6);         // upper, lower, digit and symbol
    }
}
