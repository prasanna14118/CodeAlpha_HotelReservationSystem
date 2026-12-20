# 🏨 CodeAlpha Hotel Reservation System

![Java](https://img.shields.io/badge/Java-JDK%2017%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Zero Dependencies](https://img.shields.io/badge/Dependencies-None%20(Plain%20Java)-2EA44F?style=for-the-badge)
![Interface](https://img.shields.io/badge/UI-ANSI%20Console%20%2B%20Unicode%20Boxes-00B4D8?style=for-the-badge)
![Internship](https://img.shields.io/badge/Built%20For-CodeAlpha%20Java%20Internship-7B2CBF?style=for-the-badge)

A polished, console-based **Hotel Reservation System** built in **plain Java (JDK 17+)** with zero external libraries or build tools. Designed to stand out in terminal demos with a colorful ASCII-art banner, Unicode box-drawing menus and tables, category badges, receipt cards, and a simulated payment animation.

---

## ✨ Features

- 🎨 **Standout Terminal UI** — Colorful ASCII-art banner, Unicode box-drawing menus, rounded category cards, and color-coded status output (`green` success, `red` errors, `yellow` warnings, `cyan` headers)
- 🔍 **Smart Room Availability Search** — Filter across **Standard** (`Rs. 1,500/night`), **Deluxe** (`Rs. 3,000/night`), and **Suite** (`Rs. 6,000/night`) rooms using date-range overlap detection (`newIn < existingOut && newOut > existingIn`)
- 🛏️ **End-to-End Room Booking** — Strict date validation, guest contact validation (10-digit phone, valid email with `@`), automatic total calculation (`nights × price`), and auto-generated reservation IDs (`RSV1001`, `RSV1002`, ...)
- 💳 **Simulated Payment Flow** — Supports **Card**, **UPI**, and **Cash** with a progress-bar `Processing payment...` animation, random transaction ID (`TXN-XXXXXXXX`), and timestamp
- 🧾 **Receipt Cards** — Displays a cleanly framed reservation confirmation card with guest details, stay summary, payment status, and total amount
- ❌ **Cancellations & Refunds** — Cancels confirmed bookings, immediately frees the room for new guests, marks the payment as `REFUNDED`, and displays a refund summary card
- 📋 **All Reservations Dashboard** — Formatted table summarizing all bookings with live `Confirmed` and `Cancelled` counts
- 💾 **Automatic Persistence** — Saves and loads rooms, reservations, and the reservation ID sequence to `hotel_data.dat` using Java object serialization (`ObjectOutputStream` / `ObjectInputStream`)
- 🛡️ **Graceful Fallback Controls** — Toggle `Ui.CLEAR_SCREEN` (default `false`) and `Ui.USE_COLOR` (default `true`) for plain-text terminals

---

## 🧠 Concepts Used

- **Object-Oriented Programming (OOP)** — Encapsulation, clean class responsibilities, and domain modeling
- **Abstraction & Inheritance** — Abstract `Room` base class extended by `StandardRoom`, `DeluxeRoom`, and `SuiteRoom`
- **Polymorphism** — Uniform handling of `Room` subclasses including overridden `getDescription()` methods
- **Serialization** — Persistent storage of rooms, reservations, and ID sequence via `Serializable`, `ObjectOutputStream`, and `ObjectInputStream`
- **Java Date/Time API** — `LocalDate`, `LocalDateTime`, `ChronoUnit.DAYS`, and strict `DateTimeFormatter` (`uuuu-MM-dd`)
- **Exception Handling & Validation** — `try-with-resources`, custom validation checks, and recovery from invalid input or missing/corrupt data files
- **ANSI Escape Styling & Unicode UI** — Display-width-aware box formatting, tables, colored badges, and `Thread.sleep` animations

---

## 🚀 How to Run

### Prerequisites
- **JDK 17 or higher** installed and available on your `PATH`

### Compile & Run (macOS / Linux / Bash)
```bash
javac -encoding UTF-8 *.java
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 Main
```

### Windows Note (Recommended for Best Visuals)
Use **Windows Terminal** (not the legacy Command Prompt) so emojis, Unicode box-drawing characters, and ANSI colors render cleanly. Run these commands in PowerShell:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
javac -encoding UTF-8 *.java
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" Main
```

---

## 🖥️ Sample Terminal Output

```text
╔══════════════════════════════════════════════════════════════════════════╗
║  ██╗  ██╗ ██████╗ ████████╗███████╗██╗                                   ║
║  ██║  ██║██╔═══██╗╚══██╔══╝██╔════╝██║                                   ║
║  ███████║██║   ██║   ██║   █████╗  ██║                                   ║
║  ██╔══██║██║   ██║   ██║   ██╔══╝  ██║                                   ║
║  ██║  ██║╚██████╔╝   ██║   ███████╗███████╗                              ║
║  ╚═╝  ╚═╝ ╚═════╝    ╚═╝   ╚══════╝╚══════╝                              ║
║                                                                          ║
║      ★  H O T E L   R E S E R V A T I O N   S Y S T E M  ★               ║
╠══════════════════════════════════════════════════════════════════════════╣
║ ✨  Built for CodeAlpha Java Internship  •  JDK 17+  •  Console Edition  ║
╚══════════════════════════════════════════════════════════════════════════╝

  ℹ First run detected: initialized 12 rooms (5 Standard, 4 Deluxe, 3 Suite).

╔════════════════════════════════════════════╗
║               🏨  MAIN MENU                ║
╠════════════════════════════════════════════╣
║  1. 🔍  Search available rooms             ║
║  2. 🛏️  Book a room                        ║
║  3. 📄  View booking details               ║
║  4. ❌  Cancel a reservation               ║
║  5. 📋  View all reservations              ║
║  6. 💎  View room categories & prices      ║
║  7. 🚪  Save and exit                      ║
╚════════════════════════════════════════════╝

  Processing payment of Rs. 9,000.00 via UPI...
  ✅ Payment approved! Rs. 9,000.00 received via UPI.

╔════════════════════════════════════════════════════════════╗
║               🧾  HOTEL RESERVATION RECEIPT                ║
╠════════════════════════════════════════════════════════════╣
║  Reservation ID   : RSV1001                                ║
║  Booking Status   : ● CONFIRMED                            ║
╟────────────────────────────────────────────────────────────╢
║  GUEST DETAILS                                             ║
║  Name             : Aarav Sharma                           ║
║  Phone            : 9876543210                             ║
║  Email            : aarav@example.com                      ║
╟────────────────────────────────────────────────────────────╢
║  STAY DETAILS                                              ║
║  Room             : #201  [  DELUXE  ]                     ║
║  Rate / Night     : Rs. 3,000.00                           ║
║  Check-In         : 2026-12-22                             ║
║  Check-Out        : 2026-12-25                             ║
║  Duration         : 3 nights                               ║
╟────────────────────────────────────────────────────────────╢
║  PAYMENT DETAILS                                           ║
║  Method           : UPI                                    ║
║  Transaction ID   : TXN-OBJZG6RY                           ║
║  Timestamp        : 2026-12-20 14:03:33                    ║
║  Payment Status   : PAID                                   ║
╠════════════════════════════════════════════════════════════╣
║  TOTAL AMOUNT     : Rs. 9,000.00                           ║
╚════════════════════════════════════════════════════════════╝
```

---

## 📁 Project Structure

```text
CodeAlpha_HotelReservationSystem/
├── Room.java             # Abstract base class for all room types
├── StandardRoom.java     # Standard tier room (Rs. 1,500/night)
├── DeluxeRoom.java       # Deluxe tier room (Rs. 3,000/night)
├── SuiteRoom.java        # Suite tier room (Rs. 6,000/night)
├── Guest.java            # Guest model with name, 10-digit phone, and email validation
├── Reservation.java      # Booking model, auto ID generator, and date overlap logic
├── Payment.java          # Simulated payment model with random transaction ID & timestamp
├── HotelManager.java     # Room inventory, search, booking, cancel, and serialization
├── Ui.java               # ANSI styling, ASCII banner, tables, receipt card, and animation
├── Main.java             # UTF-8 console entry point, menu loop, and input validation
├── README.md             # Project documentation and usage guide
└── .gitignore            # Ignores compiled *.class files and hotel_data.dat
```

---

## 🛏️ Room Inventory (First Run)

| Category | Rooms | Price / Night | Amenities |
| :--- | :--- | :--- | :--- |
| **Standard** | `#101` – `#105` (5) | Rs. 1,500.00 | Free Wi-Fi, Queen Bed, AC, Cable TV, Coffee Maker |
| **Deluxe** | `#201` – `#204` (4) | Rs. 3,000.00 | Free Wi-Fi, King Bed, Smart TV, Balcony, Mini Fridge, Rain Shower |
| **Suite** | `#301` – `#303` (3) | Rs. 6,000.00 | High-Speed Wi-Fi, Master King Bed, Living Lounge, Jacuzzi, Sea View, Breakfast |
