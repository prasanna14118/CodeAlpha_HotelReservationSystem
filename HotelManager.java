import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages hotel rooms, reservations, availability searches, bookings,
 * cancellations, and binary serialization to hotel_data.dat.
 */
public class HotelManager {
    public static final String DATA_FILE = "hotel_data.dat";

    public enum LoadStatus {
        LOADED,
        FIRST_RUN,
        FAILED
    }

    private List<Room> rooms;
    private List<Reservation> reservations;
    private LoadStatus lastLoadStatus = LoadStatus.FIRST_RUN;

    /**
     * Serializable snapshot containing all persisted hotel state.
     */
    private static class HotelData implements Serializable {
        private static final long serialVersionUID = 1L;

        final ArrayList<Room> rooms;
        final ArrayList<Reservation> reservations;
        final int nextReservationSequence;

        HotelData(List<Room> rooms, List<Reservation> reservations, int nextReservationSequence) {
            this.rooms = new ArrayList<>(rooms);
            this.reservations = new ArrayList<>(reservations);
            this.nextReservationSequence = nextReservationSequence;
        }
    }

    public HotelManager() {
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    /**
     * Populates the hotel with 12 default rooms on first run:
     * 5 Standard (101-105), 4 Deluxe (201-204), and 3 Suite (301-303).
     */
    private void initializeDefaultRooms() {
        rooms.clear();
        for (int i = 101; i <= 105; i++) {
            rooms.add(new StandardRoom(i));
        }
        for (int i = 201; i <= 204; i++) {
            rooms.add(new DeluxeRoom(i));
        }
        for (int i = 301; i <= 303; i++) {
            rooms.add(new SuiteRoom(i));
        }
    }

    /**
     * Loads hotel data from disk if available; otherwise creates the 12 default rooms.
     * Sets {@link #getLastLoadStatus()} to distinguish a missing file (first run)
     * from a corrupted or unreadable file.
     *
     * @return true if existing data was loaded successfully, false if initialized fresh
     */
    public boolean load() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            initializeDefaultRooms();
            reservations.clear();
            Reservation.setNextSequenceNumber(1001);
            lastLoadStatus = LoadStatus.FIRST_RUN;
            return false;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof HotelData data) {
                this.rooms = new ArrayList<>(data.rooms);
                this.reservations = new ArrayList<>(data.reservations);
                Reservation.setNextSequenceNumber(
                        Math.max(data.nextReservationSequence, computeNextSequenceFromReservations()));
                if (this.rooms.isEmpty()) {
                    initializeDefaultRooms();
                }
                lastLoadStatus = LoadStatus.LOADED;
                return true;
            }
            Ui.printWarning("Could not read " + DATA_FILE
                    + ": unrecognized data format. Initializing fresh hotel data.");
        } catch (IOException | ClassNotFoundException e) {
            String errorDetail = (e.getMessage() != null && !e.getMessage().isBlank())
                    ? e.getClass().getSimpleName() + ": " + e.getMessage()
                    : e.getClass().getSimpleName();
            Ui.printWarning("Could not load " + DATA_FILE + " (" + errorDetail
                    + "). Initializing fresh hotel data.");
        }

        initializeDefaultRooms();
        reservations.clear();
        Reservation.setNextSequenceNumber(1001);
        lastLoadStatus = LoadStatus.FAILED;
        return false;
    }

    public LoadStatus getLastLoadStatus() {
        return lastLoadStatus;
    }

    /**
     * Saves all rooms, reservations, and the reservation ID sequence to disk.
     *
     * @return true if saved successfully, false otherwise
     */
    public boolean save() {
        HotelData data = new HotelData(rooms, reservations, Reservation.getNextSequenceNumber());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(data);
            return true;
        } catch (IOException e) {
            Ui.printError("Failed to save data to " + DATA_FILE + ": " + e.getMessage());
            return false;
        }
    }

    private int computeNextSequenceFromReservations() {
        int maxNum = 1000;
        for (Reservation r : reservations) {
            String id = r.getReservationId();
            if (id != null && id.startsWith("RSV")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric custom IDs if any
                }
            }
        }
        return maxNum + 1;
    }

    /**
     * Returns true if the room has no overlapping CONFIRMED reservation for [checkIn, checkOut).
     * Overlap rule: newIn < existingOut AND newOut > existingIn.
     */
    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation r : reservations) {
            if (r.getStatus() == Reservation.Status.CONFIRMED
                    && r.getRoom().getRoomNumber() == room.getRoomNumber()
                    && r.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Builds an availability map (roomNumber -> available) for the given rooms and date range.
     */
    public Map<Integer, Boolean> getAvailabilityMap(List<Room> targetRooms,
                                                    LocalDate checkIn, LocalDate checkOut) {
        Map<Integer, Boolean> map = new LinkedHashMap<>();
        for (Room room : targetRooms) {
            map.put(room.getRoomNumber(), isRoomAvailable(room, checkIn, checkOut));
        }
        return map;
    }

    /**
     * Returns all rooms matching the requested category (or all categories when null/blank/"ALL").
     */
    public List<Room> getRoomsByCategory(String category) {
        List<Room> result = new ArrayList<>();
        boolean all = (category == null || category.trim().isEmpty()
                || category.equalsIgnoreCase("ALL"));
        for (Room room : rooms) {
            if (all || room.getCategory().equalsIgnoreCase(category.trim())) {
                result.add(room);
            }
        }
        return result;
    }

    /**
     * Searches for rooms in the given category with no overlapping CONFIRMED reservation.
     */
    public List<Room> searchAvailableRooms(String category, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        List<Room> available = new ArrayList<>();
        for (Room room : getRoomsByCategory(category)) {
            if (isRoomAvailable(room, checkIn, checkOut)) {
                available.add(room);
            }
        }
        return available;
    }

    /**
     * Validates reservation dates: check-in cannot be in the past, check-out must be after check-in.
     */
    public void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
    }

    /**
     * Validates dates and availability, calculates total cost, runs the simulated payment,
     * creates the reservation, and stores it in memory.
     */
    public Reservation bookRoom(Guest guest, int roomNumber, LocalDate checkIn,
                                LocalDate checkOut, Payment.Method paymentMethod) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest details are required.");
        }
        validateDates(checkIn, checkOut);

        Room room = findRoomByNumber(roomNumber)
                .orElseThrow(() -> new IllegalArgumentException("Room " + roomNumber + " does not exist."));

        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new IllegalStateException("Room " + roomNumber
                    + " is already booked for the selected dates (" + checkIn + " to " + checkOut + ").");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalAmount = nights * room.getPricePerNight();

        Payment payment = new Payment(paymentMethod, totalAmount);
        payment.process();

        Reservation reservation = new Reservation(guest, room, checkIn, checkOut, totalAmount, payment);
        reservations.add(reservation);
        return reservation;
    }

    /**
     * Cancels a confirmed reservation by ID, freeing the room and marking the payment refunded.
     */
    public Reservation cancelReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation '" + reservationId + "' was not found."));

        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            throw new IllegalStateException(
                    "Reservation '" + reservation.getReservationId() + "' is already cancelled.");
        }

        reservation.cancel();
        return reservation;
    }

    /**
     * Finds and displays a single reservation's receipt card.
     */
    public Reservation viewReservation(String reservationId) {
        Optional<Reservation> match = findReservation(reservationId);
        if (match.isEmpty()) {
            Ui.printError("No reservation found with ID: " + reservationId);
            return null;
        }
        Reservation reservation = match.get();
        Ui.printReceipt(reservation);
        return reservation;
    }

    /**
     * Displays all reservations in a formatted table and returns an unmodifiable view.
     */
    public List<Reservation> viewAllReservations() {
        Ui.printReservationsTable(reservations);
        return Collections.unmodifiableList(reservations);
    }

    public Optional<Reservation> findReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return Optional.empty();
        }
        String target = reservationId.trim();
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(target)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public Optional<Room> findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return Optional.of(room);
            }
        }
        return Optional.empty();
    }

    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public int getTotalRoomCount() {
        return rooms.size();
    }

    public int getConfirmedReservationCount() {
        int count = 0;
        for (Reservation r : reservations) {
            if (r.getStatus() == Reservation.Status.CONFIRMED) {
                count++;
            }
        }
        return count;
    }
}
