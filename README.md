# Hotel Management System

A desktop Hotel Management System built with **Java Swing**, featuring room booking, food ordering, and checkout/billing — all in a single-file GUI application.

## Features

- **Book Room** — Book Luxury/Deluxe Single or Double rooms, with guest details (name, contact, gender) for one or two guests.
- **Order Food** — Add food items (Sandwich, Pasta, Noodles, Coke) to a booked room's order and view the running order table.
- **Checkout & Bill** — Generate an itemized bill (room charge + food charges) and check out a room, freeing it up for future bookings.
- **Persistence** — Hotel data (`holder` object containing all room arrays) is serialized to a local `backup` file on exit, and automatically reloaded on the next launch.

## Room Types & Pricing

| Room Type            | Price (Rs.) |
|-----------------------|-------------|
| Luxury Double Room     | 4000        |
| Deluxe Double Room     | 3000        |
| Luxury Single Room     | 2200        |
| Deluxe Single Room     | 1200        |

## Food Menu

| Item      | Price (Rs.) |
|-----------|-------------|
| Sandwich  | 50          |
| Pasta     | 60          |
| Noodles   | 70          |
| Coke      | 30          |

## Getting Started

### Prerequisites

- JDK 8 or higher (uses `java.awt`, `javax.swing`)

### Compile & Run

```bash
javac Main.java
java Main
```

On first run, no `backup` file exists, so the app starts with all rooms empty. On exit, choose "Yes" when prompted to save your session — this creates/updates the `backup` file in the working directory so your data persists between runs.

## Project Structure

```
hotel-management-system/
├── Main.java   # Entire application: model classes, GUI, and main()
└── README.md
```

## License

This project is open source and available for personal or educational use.
