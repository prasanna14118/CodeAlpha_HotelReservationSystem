import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console entry point for the CodeAlpha Hotel Reservation System.
 * Provides an interactive menu loop with strict input validation and persistence.
 */
public class Main {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final Scanner SCANNER = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final HotelManager MANAGER = new HotelManager();

    public static void main(String[] args) {
        // Force UTF-8 output so box-drawing characters, ANSI styling, and emojis render cleanly
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        Ui.clearScreen();
        Ui.printBanner();

        MANAGER.load();
        switch (MANAGER.getLastLoadStatus()) {
            case LOADED -> Ui.printSuccess("Loaded saved hotel data from " + HotelManager.DATA_FILE
                    + " (" + MANAGER.getTotalRoomCount() + " rooms, "
                    + MANAGER.getConfirmedReservationCount() + " active reservations).");
            case FIRST_RUN -> Ui.printInfo("First run detected: initialized " + MANAGER.getTotalRoomCount()
                    + " rooms (5 Standard, 4 Deluxe, 3 Suite).");
            case FAILED -> Ui.printInfo("Starting with " + MANAGER.getTotalRoomCount()
                    + " default rooms (5 Standard, 4 Deluxe, 3 Suite).");
        }
        System.out.println();

        boolean running = true;
        while (running) {
            Ui.printMenu();
            Integer choice = readMenuChoice();
            if (choice == null) {
                // End of input stream: auto-save and exit cleanly
                saveAndExit();
                break;
            }

            switch (choice) {
                case 1 -> handleSearchRooms();
                case 2 -> handleBookRoom();
                case 3 -> handleViewReservation();
                case 4 -> handleCancelReservation();
                case 5 -> handleViewAllReservations();
                case 6 -> handleViewCategories();
                case 7 -> {
                    saveAndExit();
                    running = false;
                }
                default -> Ui.printError("Invalid choice. Please enter a number between 1 and 7.");
            }

            if (running) {
                System.out.println();
            }
        }
    }

    // ---------- Menu action handlers ----------

    private static void handleSearchRooms() {
        Ui.printSectionHeader("🔍  SEARCH AVAILABLE ROOMS");
        String category = readCategoryChoice(true);
        if (category == null) {
            return;
        }

        LocalDate[] dates = readValidDateRange();
        if (dates == null) {
            return;
        }
        LocalDate checkIn = dates[0];
        LocalDate checkOut = dates[1];

        List<Room> matchingRooms = MANAGER.getRoomsByCategory(category);
        Map<Integer, Boolean> availability = MANAGER.getAvailabilityMap(matchingRooms, checkIn, checkOut);
        long availableCount = availability.values().stream().filter(Boolean::booleanValue).count();

        String title = ("ALL".equalsIgnoreCase(category) ? "ALL ROOMS" : category.toUpperCase() + " ROOMS")
                + "  (" + checkIn + " to " + checkOut + ")";
        Ui.printRoomTable(matchingRooms, availability, title);

        if (availableCount > 0) {
            Ui.printSuccess(availableCount + " of " + matchingRooms.size()
                    + " room(s) available for your dates.");
        } else {
            Ui.printWarning("All rooms in this category are booked for " + checkIn + " to " + checkOut + ".");
        }
    }

    private static void handleBookRoom() {
        Ui.printSectionHeader("🛏️  BOOK A ROOM");
        String category = readCategoryChoice(true);
        if (category == null) {
            return;
        }

        LocalDate[] dates = readValidDateRange();
        if (dates == null) {
            return;
        }
        LocalDate checkIn = dates[0];
        LocalDate checkOut = dates[1];

        List<Room> matchingRooms = MANAGER.getRoomsByCategory(category);
        Map<Integer, Boolean> availability = MANAGER.getAvailabilityMap(matchingRooms, checkIn, checkOut);
        Ui.printRoomTable(matchingRooms, availability,
                "SELECT A ROOM  (" + checkIn + " to " + checkOut + ")");

        boolean anyAvailable = availability.values().stream().anyMatch(Boolean::booleanValue);
        if (!anyAvailable) {
            Ui.printWarning("No rooms are available for the selected category and dates.");
            return;
        }

        Room selectedRoom = readAvailableRoomSelection(checkIn, checkOut);
        if (selectedRoom == null) {
            return;
        }

        Guest guest = readGuestDetails();
        if (guest == null) {
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * selectedRoom.getPricePerNight();
        System.out.println();
        Ui.printInfo("Estimated total for Room #" + selectedRoom.getRoomNumber()
                + " (" + selectedRoom.getCategory() + ") × " + nights
                + (nights == 1 ? " night" : " nights") + " = " + Ui.formatCurrency(total));

        Payment.Method paymentMethod = readPaymentMethod();
        if (paymentMethod == null) {
            return;
        }

        try {
            Reservation reservation = MANAGER.bookRoom(
                    guest, selectedRoom.getRoomNumber(), checkIn, checkOut, paymentMethod);
            Ui.printReceipt(reservation);
            Ui.printSuccess("Booking confirmed! Save your Reservation ID: "
                    + reservation.getReservationId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            Ui.printError(e.getMessage());
        }
    }

    private static void handleViewReservation() {
        Ui.printSectionHeader("📄  VIEW BOOKING DETAILS");
        String id = readNonEmpty("Enter Reservation ID (e.g., RSV1001): ");
        if (id == null) {
            return;
        }
        MANAGER.viewReservation(id.toUpperCase());
    }

    private static void handleCancelReservation() {
        Ui.printSectionHeader("❌  CANCEL A RESERVATION");
        String id = readNonEmpty("Enter Reservation ID to cancel: ");
        if (id == null) {
            return;
        }

        Optional<Reservation> existing = MANAGER.findReservation(id);
        if (existing.isEmpty()) {
            Ui.printError("Reservation '" + id + "' was not found.");
            return;
        }

        Reservation target = existing.get();
        if (target.getStatus() == Reservation.Status.CANCELLED) {
            Ui.printWarning("Reservation '" + target.getReservationId() + "' is already cancelled.");
            return;
        }

        Ui.printInfo("Found: " + target.getReservationId() + " — " + target.getGuest().getName()
                + " | Room #" + target.getRoom().getRoomNumber()
                + " | " + target.getCheckIn() + " to " + target.getCheckOut()
                + " | " + Ui.formatCurrency(target.getTotalAmount()));

        Boolean confirm = readYesNo("Confirm cancellation and refund? (Y/N): ");
        if (confirm == null || !confirm) {
            Ui.printInfo("Cancellation aborted. Reservation remains CONFIRMED.");
            return;
        }

        try {
            Reservation cancelled = MANAGER.cancelReservation(id);
            Ui.printCancellationCard(cancelled);
            Ui.printSuccess("Room #" + cancelled.getRoom().getRoomNumber()
                    + " is now free and a full refund of "
                    + Ui.formatCurrency(cancelled.getTotalAmount()) + " has been initiated.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Ui.printError(e.getMessage());
        }
    }

    private static void handleViewAllReservations() {
        MANAGER.viewAllReservations();
    }

    private static void handleViewCategories() {
        Ui.printRoomCategories(MANAGER.getAllRooms());
    }

    private static void saveAndExit() {
        Ui.printDivider();
        if (MANAGER.save()) {
            Ui.printSuccess("All hotel data saved to " + HotelManager.DATA_FILE + ".");
        }
        Ui.printGoodbye();
    }

    // ---------- Input validation helpers ----------

    private static String readLine(String prompt) {
        Ui.printPrompt(prompt);
        if (!SCANNER.hasNextLine()) {
            System.out.println();
            return null;
        }
        return SCANNER.nextLine().trim();
    }

    private static Integer readMenuChoice() {
        while (true) {
            String input = readLine("Enter your choice (1-7): ");
            if (input == null) {
                return null;
            }
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 7) {
                    return choice;
                }
                Ui.printError("Please enter a valid option from 1 to 7.");
            } catch (NumberFormatException e) {
                Ui.printError("Invalid input. Please enter a number from 1 to 7.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return null;
            }
            if (!input.isEmpty()) {
                return input;
            }
            Ui.printError("This field cannot be empty. Please try again.");
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return null;
            }
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                Ui.printError("Invalid date. Please use strict yyyy-MM-dd format (e.g., "
                        + LocalDate.now().plusDays(1) + ").");
            }
        }
    }

    private static LocalDate[] readValidDateRange() {
        LocalDate today = LocalDate.now();
        LocalDate checkIn;
        while (true) {
            checkIn = readDate("Check-in date (yyyy-MM-dd, today=" + today + "): ");
            if (checkIn == null) {
                return null;
            }
            if (!checkIn.isBefore(today)) {
                break;
            }
            Ui.printError("Check-in date cannot be in the past.");
        }

        while (true) {
            LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");
            if (checkOut == null) {
                return null;
            }
            if (checkOut.isAfter(checkIn)) {
                return new LocalDate[]{checkIn, checkOut};
            }
            Ui.printError("Check-out date must be after check-in date (" + checkIn + ").");
        }
    }

    private static String readCategoryChoice(boolean allowAll) {
        System.out.println("  Categories:  1) Standard (Rs. 1,500)   2) Deluxe (Rs. 3,000)   3) Suite (Rs. 6,000)"
                + (allowAll ? "   4) All" : ""));
        while (true) {
            String input = readLine(allowAll ? "Choose category (1-4 or name): " : "Choose category (1-3 or name): ");
            if (input == null) {
                return null;
            }
            switch (input.toUpperCase()) {
                case "1", "STANDARD" -> {
                    return StandardRoom.CATEGORY;
                }
                case "2", "DELUXE" -> {
                    return DeluxeRoom.CATEGORY;
                }
                case "3", "SUITE" -> {
                    return SuiteRoom.CATEGORY;
                }
                case "4", "ALL" -> {
                    if (allowAll) {
                        return "ALL";
                    }
                }
                default -> {
                    // fall through to error message
                }
            }
            Ui.printError("Invalid category choice. Enter "
                    + (allowAll ? "1-4 (Standard, Deluxe, Suite, or All)." : "1-3 (Standard, Deluxe, or Suite)."));
        }
    }

    private static Room readAvailableRoomSelection(LocalDate checkIn, LocalDate checkOut) {
        while (true) {
            String input = readLine("Enter Room Number to book (or 0 to cancel): ");
            if (input == null) {
                return null;
            }
            int roomNumber;
            try {
                roomNumber = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                Ui.printError("Please enter a valid numeric room number.");
                continue;
            }

            if (roomNumber == 0) {
                Ui.printInfo("Booking cancelled.");
                return null;
            }

            Optional<Room> roomOpt = MANAGER.findRoomByNumber(roomNumber);
            if (roomOpt.isEmpty()) {
                Ui.printError("Room #" + roomNumber + " does not exist. Choose a room from the table above.");
                continue;
            }

            Room room = roomOpt.get();
            if (!MANAGER.isRoomAvailable(room, checkIn, checkOut)) {
                Ui.printError("Room #" + roomNumber + " is already booked for "
                        + checkIn + " to " + checkOut + ". Please pick an available room.");
                continue;
            }

            return room;
        }
    }

    private static Guest readGuestDetails() {
        System.out.println();
        Ui.printInfo("Enter guest details:");

        String name;
        while (true) {
            name = readNonEmpty("Full Name: ");
            if (name == null) {
                return null;
            }
            if (Guest.isValidName(name)) {
                break;
            }
            Ui.printError("Guest name cannot be empty.");
        }

        String phone;
        while (true) {
            phone = readLine("Phone Number (10 digits): ");
            if (phone == null) {
                return null;
            }
            if (Guest.isValidPhone(phone)) {
                break;
            }
            Ui.printError("Invalid phone number. Please enter exactly 10 digits.");
        }

        String email;
        while (true) {
            email = readLine("Email Address: ");
            if (email == null) {
                return null;
            }
            if (Guest.isValidEmail(email)) {
                break;
            }
            Ui.printError("Invalid email address. Please enter a valid email containing '@'.");
        }

        return new Guest(name, phone, email);
    }

    private static Payment.Method readPaymentMethod() {
        System.out.println();
        System.out.println("  Payment Methods:  1) 💳 Card   2) 📱 UPI   3) 💵 Cash");
        while (true) {
            String input = readLine("Select payment method (1-3 or name): ");
            if (input == null) {
                return null;
            }
            switch (input.toUpperCase()) {
                case "1", "CARD" -> {
                    return Payment.Method.CARD;
                }
                case "2", "UPI" -> {
                    return Payment.Method.UPI;
                }
                case "3", "CASH" -> {
                    return Payment.Method.CASH;
                }
                default -> Ui.printError("Invalid payment method. Choose 1 (Card), 2 (UPI), or 3 (Cash).");
            }
        }
    }

    private static Boolean readYesNo(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return null;
            }
            if (input.equalsIgnoreCase("Y") || input.equalsIgnoreCase("YES")) {
                return true;
            }
            if (input.equalsIgnoreCase("N") || input.equalsIgnoreCase("NO")) {
                return false;
            }
            Ui.printError("Please enter Y or N.");
        }
    }
}
