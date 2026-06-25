# Java GUI Airplane Ticketing System

Java Swing airline ticketing app with MySQL-backed flight browsing, booking, viewing, and cancellation.

## Features

- Flight browsing by type and destination
- Booking flow with:
  - One-way and two-way trip selection
  - Return date validation for two-way trips
  - Seat availability checks
  - Class, baggage, insurance, discount, and payment options
- Booking viewer and cancellation module

## Requirements

- Java 21+
- MySQL 8+
- Maven 3.9+ (recommended)

## Database Setup

1. Create schema and tables:
   - Run `db/schema.sql`
2. Ensure MySQL is running and reachable.

## Configuration

`JDBC` reads values in this order: Java system properties, then environment variables, then defaults.

- `db.url` / `CPG_DB_URL` (default: `jdbc:mysql://localhost:3306/cpgfinals`)
- `db.user` / `CPG_DB_USER` (default: `root`)
- `db.password` / `CPG_DB_PASSWORD` (default: empty)

Example (PowerShell):

```powershell
$env:CPG_DB_URL="jdbc:mysql://localhost:3306/cpgfinals"
$env:CPG_DB_USER="root"
$env:CPG_DB_PASSWORD="your_password"
```

## Build

```powershell
mvn clean compile
```

## Run (Eclipse)

Run `mainPackage.MainMenu`.

## Notes

- The two-way booking flow is implemented in `src/mainPackage/BookFlightPanel.java`:
  - Trip toggle (`One Way` / `Two Way`)
  - Return date requirement and validation
  - Fare doubling for two-way trips
  - Saved booking fields `trip_type`, `return_date`, and `return_destination`
