import java.io.Serializable;

/**
 * Represents a hotel guest with validated contact information.
 */
public class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String phone;
    private final String email;

    public Guest(String name, String phone, String email) {
        String cleanName = name == null ? "" : name.trim();
        String cleanPhone = phone == null ? "" : phone.trim();
        String cleanEmail = email == null ? "" : email.trim();

        if (!isValidName(cleanName)) {
            throw new IllegalArgumentException("Guest name cannot be empty.");
        }
        if (!isValidPhone(cleanPhone)) {
            throw new IllegalArgumentException("Phone number must contain exactly 10 digits.");
        }
        if (!isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email address must contain '@'.");
        }

        this.name = cleanName;
        this.phone = cleanPhone;
        this.email = cleanEmail;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.trim().matches("\\d{10}");
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        return !trimmed.isEmpty()
                && !trimmed.contains(" ")
                && atIndex > 0
                && atIndex < trimmed.length() - 1;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return String.format("%s (Phone: %s, Email: %s)", name, phone, email);
    }
}
