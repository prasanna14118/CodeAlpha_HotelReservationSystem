import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a guest's reservation for a specific room and date range.
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        CONFIRMED,
        CANCELLED
    }

    private static int nextSequenceNumber = 1001;

    private final String reservationId;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private Status status;
    private final Payment payment;

    public Reservation(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                       double totalAmount, Payment payment) {
        if (guest == null || room == null || checkIn == null || checkOut == null || payment == null) {
            throw new IllegalArgumentException("Reservation details cannot be null.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        this.reservationId = generateNextId();
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = Status.CONFIRMED;
        this.payment = payment;
    }

    private static synchronized String generateNextId() {
        return "RSV" + (nextSequenceNumber++);
    }

    public static synchronized int getNextSequenceNumber() {
        return nextSequenceNumber;
    }

    public static synchronized void setNextSequenceNumber(int value) {
        nextSequenceNumber = Math.max(1001, value);
    }

    /**
     * Checks whether the requested date range overlaps with this reservation.
     * Overlap rule: newIn < existingOut AND newOut > existingIn.
     */
    public boolean overlaps(LocalDate newIn, LocalDate newOut) {
        return newIn.isBefore(this.checkOut) && newOut.isAfter(this.checkIn);
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public void cancel() {
        this.status = Status.CANCELLED;
        if (this.payment != null) {
            this.payment.refund();
        }
    }

    public String getReservationId() {
        return reservationId;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Status getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Room %d (%s) | %s to %s (%d nights) | Rs. %.2f | %s",
                reservationId, guest.getName(), room.getRoomNumber(), room.getCategory(),
                checkIn, checkOut, getNights(), totalAmount, status);
    }
}
