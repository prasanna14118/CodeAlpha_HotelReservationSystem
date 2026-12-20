import java.io.Serializable;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a simulated hotel booking payment.
 * No real payment gateway is contacted; a transaction ID and timestamp are generated locally.
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Method {
        CARD("Card"),
        UPI("UPI"),
        CASH("Cash");

        private final String displayName;

        Method(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum Status {
        PENDING,
        PAID,
        REFUNDED
    }

    private static final String ID_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Method method;
    private final double amount;
    private final String transactionId;
    private Status status;
    private LocalDateTime timestamp;

    public Payment(Method method, double amount) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        this.method = method;
        this.amount = amount;
        this.transactionId = generateTransactionId();
        this.status = Status.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    private static String generateTransactionId() {
        StringBuilder sb = new StringBuilder("TXN-");
        for (int i = 0; i < 8; i++) {
            sb.append(ID_CHARS.charAt(RANDOM.nextInt(ID_CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * Simulates processing this payment with a short terminal animation.
     */
    public void process() {
        Ui.animatePayment(method.getDisplayName(), amount);
        this.status = Status.PAID;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Marks this payment as refunded when a reservation is cancelled.
     */
    public void refund() {
        if (this.status == Status.PAID) {
            this.status = Status.REFUNDED;
            this.timestamp = LocalDateTime.now();
        }
    }

    public Method getMethod() {
        return method;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TS_FORMAT);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Rs. %.2f | %s | %s",
                transactionId, method.getDisplayName(), amount, status, getFormattedTimestamp());
    }
}
