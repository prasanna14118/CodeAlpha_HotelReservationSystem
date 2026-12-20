import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Centralized terminal UI helpers using ANSI escape codes, Unicode box-drawing
 * characters, colored status badges, formatted tables, receipt cards, and
 * a simulated payment processing animation.
 */
public final class Ui {
    // Toggle screen clearing on startup (disabled by default to preserve
    // scrollback)
    public static final boolean CLEAR_SCREEN = false;

    // Set to false for plain-text output without ANSI escape codes
    public static final boolean USE_COLOR = true;

    // ANSI escape codes
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";

    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";

    private static final String BRIGHT_RED = "\u001B[91m";
    private static final String BRIGHT_GREEN = "\u001B[92m";
    private static final String BRIGHT_YELLOW = "\u001B[93m";
    private static final String BRIGHT_BLUE = "\u001B[94m";
    private static final String BRIGHT_MAGENTA = "\u001B[95m";
    private static final String BRIGHT_CYAN = "\u001B[96m";
    private static final String BRIGHT_WHITE = "\u001B[97m";

    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;\\d]*m");

    private Ui() {
        // Utility class
    }

    private static String style(String text, String... codes) {
        if (!USE_COLOR || codes.length == 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            sb.append(code);
        }
        sb.append(text).append(RESET);
        return sb.toString();
    }

    /**
     * Clears the terminal only when CLEAR_SCREEN is true.
     */
    public static void clearScreen() {
        if (CLEAR_SCREEN) {
            System.out.print("\u001B[H\u001B[2J");
            System.out.flush();
        }
    }

    /**
     * Prints the startup ASCII-art banner with project branding.
     */
    public static void printBanner() {
        String border = "═".repeat(74);
        String top = style("╔" + border + "╗", BRIGHT_CYAN, BOLD);
        String mid = style("╠" + border + "╣", BRIGHT_CYAN, BOLD);
        String bot = style("╚" + border + "╝", BRIGHT_CYAN, BOLD);

        System.out.println();
        System.out.println(top);
        System.out.println(boxLine(style("  ██╗  ██╗ ██████╗ ████████╗███████╗██╗     ", BRIGHT_CYAN, BOLD), 74));
        System.out.println(boxLine(style("  ██║  ██║██╔═══██╗╚══██╔══╝██╔════╝██║     ", BRIGHT_CYAN, BOLD), 74));
        System.out.println(boxLine(style("  ███████║██║   ██║   ██║   █████╗  ██║     ", BRIGHT_BLUE, BOLD), 74));
        System.out.println(boxLine(style("  ██╔══██║██║   ██║   ██║   ██╔══╝  ██║     ", BRIGHT_BLUE, BOLD), 74));
        System.out.println(boxLine(style("  ██║  ██║╚██████╔╝   ██║   ███████╗███████╗", BRIGHT_MAGENTA, BOLD), 74));
        System.out.println(boxLine(style("  ╚═╝  ╚═╝ ╚═════╝    ╚═╝   ╚══════╝╚══════╝", BRIGHT_MAGENTA, BOLD), 74));
        System.out.println(boxLine("", 74));
        System.out.println(boxLine(
                style("      ★  H O T E L   R E S E R V A T I O N   S Y S T E M  ★", BRIGHT_YELLOW, BOLD), 74));
        System.out.println(mid);
        System.out.println(boxLine(centerText(
                style("Built for CodeAlpha Java Internship  •  JDK 17+  •  Console Edition", BRIGHT_WHITE), 74),
                74));
        System.out.println(bot);
        System.out.println();
    }

    /**
     * Prints the boxed main menu with Unicode borders.
     */
    public static void printMenu() {
        int innerWidth = 44;
        String border = "═".repeat(innerWidth);
        System.out.println(style("╔" + border + "╗", CYAN, BOLD));
        System.out.println(boxLine(centerText(style("MAIN MENU", BRIGHT_YELLOW, BOLD), innerWidth), innerWidth));
        System.out.println(style("╠" + border + "╣", CYAN, BOLD));
        System.out.println(boxLine("  " + style("1.", BRIGHT_CYAN, BOLD) + " Search available rooms", innerWidth));
        System.out.println(boxLine("  " + style("2.", BRIGHT_CYAN, BOLD) + " Book a room", innerWidth));
        System.out.println(boxLine("  " + style("3.", BRIGHT_CYAN, BOLD) + " View booking details", innerWidth));
        System.out.println(boxLine("  " + style("4.", BRIGHT_CYAN, BOLD) + " Cancel a reservation", innerWidth));
        System.out.println(boxLine("  " + style("5.", BRIGHT_CYAN, BOLD) + " View all reservations", innerWidth));
        System.out.println(
                boxLine("  " + style("6.", BRIGHT_CYAN, BOLD) + " View room categories & prices", innerWidth));
        System.out.println(boxLine("  " + style("7.", BRIGHT_CYAN, BOLD) + " Save and exit", innerWidth));
        System.out.println(style("╚" + border + "╝", CYAN, BOLD));
    }

    public static void printSectionHeader(String title) {
        String cleanTitle = stripEmojis(title);
        int width = Math.max(46, visibleWidth(cleanTitle) + 6);
        System.out.println();
        System.out.println(style("╭" + "─".repeat(width) + "╮", CYAN));
        System.out.println(
                style("│ ", CYAN) + padRight(style(cleanTitle, BRIGHT_CYAN, BOLD), width - 2) + style(" │", CYAN));
        System.out.println(style("╰" + "─".repeat(width) + "╯", CYAN));
    }

    public static void printDivider() {
        System.out.println(style("─".repeat(76), DIM));
    }

    public static void printPrompt(String text) {
        System.out.print(style("▸ " + text, BRIGHT_WHITE, BOLD));
        System.out.flush();
    }

    public static void printSuccess(String message) {
        System.out.println(style("  ✔ " + message, BRIGHT_GREEN, BOLD));
    }

    public static void printError(String message) {
        System.out.println(style("  ✖ " + message, BRIGHT_RED, BOLD));
    }

    public static void printWarning(String message) {
        System.out.println(style("  ! " + message, BRIGHT_YELLOW, BOLD));
    }

    public static void printInfo(String message) {
        System.out.println(style("  ℹ " + message, BRIGHT_CYAN));
    }

    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "Rs. %,.2f", amount);
    }

    /**
     * Returns a styled badge label for the given room category.
     */
    public static String categoryBadge(String category) {
        String label = category == null ? "UNKNOWN" : category.toUpperCase(Locale.ROOT);
        return switch (label) {
            case "STANDARD" -> style("[ STANDARD ]", BRIGHT_BLUE, BOLD);
            case "DELUXE" -> style("[  DELUXE  ]", BRIGHT_MAGENTA, BOLD);
            case "SUITE" -> style("[  SUITE   ]", BRIGHT_YELLOW, BOLD);
            default -> style("[ " + label + " ]", WHITE, BOLD);
        };
    }

    /**
     * Prints a formatted room table with colored availability and category badges.
     */
    public static void printRoomTable(List<Room> rooms, Map<Integer, Boolean> availability, String title) {
        printSectionHeader(title);
        if (rooms.isEmpty()) {
            printWarning("No rooms matched your criteria.");
            return;
        }

        int wRoom = 6;
        int wCat = 14;
        int wPrice = 15;
        int wStatus = 13;
        int wAmen = 36;

        String top = "┌" + "─".repeat(wRoom) + "┬" + "─".repeat(wCat) + "┬"
                + "─".repeat(wPrice) + "┬" + "─".repeat(wStatus) + "┬" + "─".repeat(wAmen) + "┐";
        String mid = "├" + "─".repeat(wRoom) + "┼" + "─".repeat(wCat) + "┼"
                + "─".repeat(wPrice) + "┼" + "─".repeat(wStatus) + "┼" + "─".repeat(wAmen) + "┤";
        String bot = "└" + "─".repeat(wRoom) + "┴" + "─".repeat(wCat) + "┴"
                + "─".repeat(wPrice) + "┴" + "─".repeat(wStatus) + "┴" + "─".repeat(wAmen) + "┘";

        System.out.println(style(top, CYAN));
        System.out.println(tableRow(
                new String[] {
                        style("Room", BRIGHT_CYAN, BOLD),
                        style("Category", BRIGHT_CYAN, BOLD),
                        style("Price / Night", BRIGHT_CYAN, BOLD),
                        style("Status", BRIGHT_CYAN, BOLD),
                        style("Amenities", BRIGHT_CYAN, BOLD)
                },
                new int[] { wRoom, wCat, wPrice, wStatus, wAmen }));
        System.out.println(style(mid, CYAN));

        for (Room room : rooms) {
            boolean isAvailable = availability.getOrDefault(room.getRoomNumber(), true);
            String statusText = isAvailable
                    ? style("● Available", BRIGHT_GREEN, BOLD)
                    : style("● Booked", BRIGHT_RED, BOLD);

            List<String> wrappedAmenities = wrapText(room.getAmenities(), wAmen - 4);
            System.out.println(tableRow(
                    new String[] {
                            style("#" + room.getRoomNumber(), BRIGHT_WHITE, BOLD),
                            categoryBadge(room.getCategory()),
                            style(formatCurrency(room.getPricePerNight()), WHITE),
                            statusText,
                            wrappedAmenities.get(0)
                    },
                    new int[] { wRoom, wCat, wPrice, wStatus, wAmen }));

            for (int i = 1; i < wrappedAmenities.size(); i++) {
                System.out.println(tableRow(
                        new String[] { "", "", "", "", style(wrappedAmenities.get(i), DIM) },
                        new int[] { wRoom, wCat, wPrice, wStatus, wAmen }));
            }
        }
        System.out.println(style(bot, CYAN));
    }

    /**
     * Prints a showcase of all room categories, counts, prices, amenities, and
     * descriptions.
     */
    public static void printRoomCategories(List<Room> allRooms) {
        printSectionHeader("ROOM CATEGORIES & PRICING");

        Map<String, List<Room>> grouped = new LinkedHashMap<>();
        for (Room room : allRooms) {
            grouped.computeIfAbsent(room.getCategory(), k -> new ArrayList<>()).add(room);
        }

        int innerWidth = 74;
        for (Map.Entry<String, List<Room>> entry : grouped.entrySet()) {
            List<Room> group = entry.getValue();
            Room sample = group.get(0);
            int firstNo = group.get(0).getRoomNumber();
            int lastNo = group.get(group.size() - 1).getRoomNumber();

            String borderColor = switch (sample.getCategory().toUpperCase(Locale.ROOT)) {
                case "STANDARD" -> BRIGHT_BLUE;
                case "DELUXE" -> BRIGHT_MAGENTA;
                case "SUITE" -> BRIGHT_YELLOW;
                default -> CYAN;
            };

            System.out.println(style("╭" + "─".repeat(innerWidth) + "╮", borderColor));
            String header = "  " + categoryBadge(sample.getCategory()) + "   "
                    + style(formatCurrency(sample.getPricePerNight()) + " / night", BRIGHT_GREEN, BOLD)
                    + style("   (" + group.size() + " rooms: #" + firstNo + "-#" + lastNo + ")", DIM);
            System.out.println(roundedBoxLine(header, innerWidth, borderColor));
            for (String line : wrapText(sample.getDescription(), innerWidth - 4)) {
                System.out.println(roundedBoxLine("  " + style(line, BRIGHT_WHITE), innerWidth, borderColor));
            }
            for (String line : wrapText("Amenities: " + sample.getAmenities(), innerWidth - 4)) {
                System.out.println(roundedBoxLine("  " + style(line, CYAN), innerWidth, borderColor));
            }
            System.out.println(style("╰" + "─".repeat(innerWidth) + "╯", borderColor));
        }
    }

    /**
     * Prints a booking confirmation receipt card with full guest, room, date, and
     * payment details.
     */
    public static void printReceipt(Reservation reservation) {
        int innerWidth = 60;
        String border = "═".repeat(innerWidth);
        String thin = "─".repeat(innerWidth);
        boolean confirmed = reservation.getStatus() == Reservation.Status.CONFIRMED;
        String statusBadge = confirmed
                ? style("● CONFIRMED", BRIGHT_GREEN, BOLD)
                : style("● CANCELLED", BRIGHT_RED, BOLD);

        Payment payment = reservation.getPayment();
        String payStatus = switch (payment.getStatus()) {
            case PAID -> style("PAID", BRIGHT_GREEN, BOLD);
            case REFUNDED -> style("REFUNDED", BRIGHT_YELLOW, BOLD);
            case PENDING -> style("PENDING", YELLOW, BOLD);
        };

        System.out.println();
        System.out.println(style("╔" + border + "╗", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(centerText(
                style("HOTEL RESERVATION RECEIPT", BRIGHT_YELLOW, BOLD), innerWidth), innerWidth));
        System.out.println(style("╠" + border + "╣", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(kvRow("Reservation ID",
                style(reservation.getReservationId(), BRIGHT_WHITE, BOLD), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Booking Status", statusBadge, innerWidth), innerWidth));
        System.out.println(style("╟" + thin + "╢", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(style("  GUEST DETAILS", CYAN, BOLD), innerWidth));
        System.out.println(boxLine(kvRow("Name", reservation.getGuest().getName(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Phone", reservation.getGuest().getPhone(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Email", reservation.getGuest().getEmail(), innerWidth), innerWidth));
        System.out.println(style("╟" + thin + "╢", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(style("  STAY DETAILS", CYAN, BOLD), innerWidth));
        System.out.println(boxLine(kvRow("Room",
                "#" + reservation.getRoom().getRoomNumber() + "  " + categoryBadge(reservation.getRoom().getCategory()),
                innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Rate / Night",
                formatCurrency(reservation.getRoom().getPricePerNight()), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Check-In", reservation.getCheckIn().toString(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Check-Out", reservation.getCheckOut().toString(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Duration",
                reservation.getNights() + (reservation.getNights() == 1 ? " night" : " nights"), innerWidth),
                innerWidth));
        System.out.println(style("╟" + thin + "╢", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(style("  PAYMENT DETAILS", CYAN, BOLD), innerWidth));
        System.out.println(boxLine(kvRow("Method", payment.getMethod().getDisplayName(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Transaction ID", payment.getTransactionId(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Timestamp", payment.getFormattedTimestamp(), innerWidth), innerWidth));
        System.out.println(boxLine(kvRow("Payment Status", payStatus, innerWidth), innerWidth));
        System.out.println(style("╠" + border + "╣", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(kvRow("TOTAL AMOUNT",
                style(formatCurrency(reservation.getTotalAmount()), BRIGHT_GREEN, BOLD), innerWidth), innerWidth));
        System.out.println(style("╚" + border + "╝", BRIGHT_CYAN, BOLD));
        System.out.println();
    }

    /**
     * Prints a summary card after a reservation is cancelled.
     */
    public static void printCancellationCard(Reservation reservation) {
        int innerWidth = 58;
        String border = "═".repeat(innerWidth);
        System.out.println();
        System.out.println(style("╔" + border + "╗", BRIGHT_YELLOW, BOLD));
        System.out.println(styledBoxLine(centerText(
                style("RESERVATION CANCELLED", BRIGHT_RED, BOLD), innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(style("╠" + border + "╣", BRIGHT_YELLOW, BOLD));
        System.out.println(styledBoxLine(kvRow("Reservation ID",
                reservation.getReservationId(), innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(styledBoxLine(kvRow("Room Freed",
                "#" + reservation.getRoom().getRoomNumber() + " (" + reservation.getRoom().getCategory() + ")",
                innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(styledBoxLine(kvRow("Refund Amount",
                style(formatCurrency(reservation.getTotalAmount()), BRIGHT_GREEN, BOLD),
                innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(styledBoxLine(kvRow("Payment Status",
                style("REFUNDED (Simulated)", BRIGHT_YELLOW, BOLD),
                innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(styledBoxLine(kvRow("Refund Ref.",
                reservation.getPayment().getTransactionId(), innerWidth), innerWidth, BRIGHT_YELLOW));
        System.out.println(style("╚" + border + "╝", BRIGHT_YELLOW, BOLD));
        System.out.println();
    }

    /**
     * Prints all reservations in a compact formatted table.
     */
    public static void printReservationsTable(List<Reservation> reservations) {
        printSectionHeader("ALL RESERVATIONS");
        if (reservations.isEmpty()) {
            printInfo("No reservations have been made yet.");
            return;
        }

        int wId = 9;
        int wGuest = 18;
        int wRoom = 12;
        int wDates = 24;
        int wTotal = 16;
        int wStatus = 12;

        String top = "┌" + "─".repeat(wId) + "┬" + "─".repeat(wGuest) + "┬" + "─".repeat(wRoom)
                + "┬" + "─".repeat(wDates) + "┬" + "─".repeat(wTotal) + "┬" + "─".repeat(wStatus) + "┐";
        String mid = "├" + "─".repeat(wId) + "┼" + "─".repeat(wGuest) + "┼" + "─".repeat(wRoom)
                + "┼" + "─".repeat(wDates) + "┼" + "─".repeat(wTotal) + "┼" + "─".repeat(wStatus) + "┤";
        String bot = "└" + "─".repeat(wId) + "┴" + "─".repeat(wGuest) + "┴" + "─".repeat(wRoom)
                + "┴" + "─".repeat(wDates) + "┴" + "─".repeat(wTotal) + "┴" + "─".repeat(wStatus) + "┘";

        System.out.println(style(top, CYAN));
        System.out.println(tableRow(
                new String[] {
                        style("ID", BRIGHT_CYAN, BOLD),
                        style("Guest", BRIGHT_CYAN, BOLD),
                        style("Room", BRIGHT_CYAN, BOLD),
                        style("Stay Dates", BRIGHT_CYAN, BOLD),
                        style("Total", BRIGHT_CYAN, BOLD),
                        style("Status", BRIGHT_CYAN, BOLD)
                },
                new int[] { wId, wGuest, wRoom, wDates, wTotal, wStatus }));
        System.out.println(style(mid, CYAN));

        int confirmedCount = 0;
        int cancelledCount = 0;
        for (Reservation r : reservations) {
            boolean confirmed = r.getStatus() == Reservation.Status.CONFIRMED;
            if (confirmed) {
                confirmedCount++;
            } else {
                cancelledCount++;
            }
            String status = confirmed
                    ? style("CONFIRMED", BRIGHT_GREEN, BOLD)
                    : style("CANCELLED", BRIGHT_RED, BOLD);

            System.out.println(tableRow(
                    new String[] {
                            style(r.getReservationId(), BRIGHT_WHITE, BOLD),
                            truncate(r.getGuest().getName(), wGuest - 2),
                            "#" + r.getRoom().getRoomNumber() + " "
                                    + r.getRoom().getCategory().substring(0, 3).toUpperCase(Locale.ROOT),
                            r.getCheckIn() + "→" + r.getCheckOut(),
                            formatCurrency(r.getTotalAmount()),
                            status
                    },
                    new int[] { wId, wGuest, wRoom, wDates, wTotal, wStatus }));
        }
        System.out.println(style(bot, CYAN));
        System.out.println(style("  Total: " + reservations.size() + "   ", DIM)
                + style("Confirmed: " + confirmedCount, BRIGHT_GREEN) + "   "
                + style("Cancelled: " + cancelledCount, BRIGHT_RED));
    }

    /**
     * Plays a short simulated payment processing animation using Thread.sleep.
     */
    public static void animatePayment(String method, double amount) {
        String[] spinner = { "⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏" };
        int totalSteps = 10;
        System.out.println();
        System.out.println(style("  Processing payment of " + formatCurrency(amount)
                + " via " + method + "...", BRIGHT_CYAN, BOLD));

        for (int i = 1; i <= totalSteps; i++) {
            String filled = "█".repeat(i * 2);
            String empty = "░".repeat((totalSteps - i) * 2);
            int percent = i * 10;
            String frame = spinner[(i - 1) % spinner.length];
            System.out.print("\r  "
                    + style(frame, BRIGHT_YELLOW, BOLD) + " ["
                    + style(filled, BRIGHT_GREEN) + style(empty, DIM) + "] "
                    + style(percent + "%", BRIGHT_CYAN, BOLD) + "   ");
            System.out.flush();
            try {
                Thread.sleep(95);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("\r  " + style("✅ Payment approved! " + formatCurrency(amount)
                + " received via " + method + ".          ", BRIGHT_GREEN, BOLD));
    }

    /**
     * Prints a farewell card on exit.
     */
    public static void printGoodbye() {
        int innerWidth = 54;
        String border = "═".repeat(innerWidth);
        System.out.println();
        System.out.println(style("╔" + border + "╗", BRIGHT_CYAN, BOLD));
        System.out.println(boxLine(centerText(
                style("Thank you for choosing our hotel!", BRIGHT_YELLOW, BOLD), innerWidth), innerWidth));
        System.out.println(boxLine(centerText(
                style("Built for CodeAlpha Java Internship", BRIGHT_WHITE), innerWidth), innerWidth));
        System.out.println(style("╚" + border + "╝", BRIGHT_CYAN, BOLD));
        System.out.println();
    }

    // ---------- Formatting & width helpers ----------

    private static String boxLine(String content, int innerWidth) {
        return styledBoxLine(content, innerWidth, BRIGHT_CYAN);
    }

    private static String roundedBoxLine(String content, int innerWidth, String borderColor) {
        return style("│", borderColor) + padRight(content, innerWidth) + style("│", borderColor);
    }

    private static String styledBoxLine(String content, int innerWidth, String borderColor) {
        return style("║", borderColor, BOLD) + padRight(content, innerWidth) + style("║", borderColor, BOLD);
    }

    private static String kvRow(String key, String value, int innerWidth) {
        String left = "  " + style(padRight(key, 17), CYAN) + style(": ", DIM) + value;
        return padRight(left, innerWidth);
    }

    private static String tableRow(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append(style("│", CYAN));
        for (int i = 0; i < cells.length; i++) {
            sb.append(" ").append(padRight(cells[i], widths[i] - 2)).append(" ").append(style("│", CYAN));
        }
        return sb.toString();
    }

    private static String centerText(String text, int targetWidth) {
        int vis = visibleWidth(text);
        if (vis >= targetWidth) {
            return text;
        }
        int leftPad = (targetWidth - vis) / 2;
        int rightPad = targetWidth - vis - leftPad;
        return " ".repeat(leftPad) + text + " ".repeat(rightPad);
    }

    private static String padRight(String text, int targetWidth) {
        int vis = visibleWidth(text);
        if (vis >= targetWidth) {
            return text;
        }
        return text + " ".repeat(targetWidth - vis);
    }

    private static String truncate(String text, int maxWidth) {
        if (text.length() <= maxWidth) {
            return text;
        }
        return text.substring(0, Math.max(0, maxWidth - 3)) + "...";
    }

    private static List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.length() == 0) {
                current.append(word);
            } else if (current.length() + 1 + word.length() <= maxWidth) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

    /**
     * Estimates terminal display width after stripping ANSI codes.
     * Treats common double-width emojis as 2 columns so Unicode boxes stay aligned.
     */
    private static int visibleWidth(String text) {
        String stripped = ANSI_PATTERN.matcher(text).replaceAll("");
        int width = 0;
        for (int i = 0; i < stripped.length();) {
            int cp = stripped.codePointAt(i);
            i += Character.charCount(cp);
            // Skip zero-width variation selectors and joiners
            if (cp == 0xFE0F || cp == 0xFE0E || cp == 0x200D) {
                continue;
            }
            if (isWideEmoji(cp)) {
                width += 2;
            } else {
                width += 1;
            }
        }
        return width;
    }

    private static String stripEmojis(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length();) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0xFE0F || cp == 0xFE0E || cp == 0x200D || isWideEmoji(cp)) {
                continue;
            }
            sb.appendCodePoint(cp);
        }
        return sb.toString().trim();
    }

    private static boolean isWideEmoji(int cp) {
        return cp >= 0x1F300 && cp <= 0x1FAFF
                || cp == 0x2705 // ✅
                || cp == 0x2728 // ✨
                || cp == 0x274C; // ❌
    }
}
