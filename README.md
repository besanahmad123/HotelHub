# HotelHub — Hotel Management System

HotelHub is a console-based hotel management system built with **Java 17**, **Maven**, and **JUnit 5**. It manages room inventory, reservations, dynamic pricing, payments, refunds, housekeeping, and guest notifications across three distinct user roles: **Receptionist**, **Housekeeping**, and **Manager**.

This project is a complete architectural refactoring of a tightly coupled legacy monolith into a clean, modular, and extensible codebase following **OOP** and **SOLID** principles[cite: 265, 269].

---

## Key Features & User Roles

* **Receptionist:** Create and cancel bookings, handle guest check-in and check-out, apply room extras, process payments/refunds, and undo/redo recent state-changing actions[cite: 265, 270, 272].
* **Housekeeping:** View room cleaning statuses and update rooms once cleaned[cite: 265, 266].
* **Manager:** View system audit logs, revenue summaries, and run built-in acceptance test scenarios[cite: 265, 268, 272].

---

## Architecture & Design Patterns

The codebase is organized under the `edu.najah` package into dedicated layers (`model`, `repository`, `pricing`, `payment`, `notification`, `service`, `command`, `audit`, `infrastructure`, and `app`)[cite: 268].

To eliminate rigid conditional logic (`if/else`, `switch`, `instanceof`) and tight coupling, the following design patterns were implemented:

1. **Factory Method (`RoomCreator`):** Instantiates different room types (`Single`, `Double`, `Suite`) loaded from `rooms.txt` without exposing creation logic[cite: 270].
2. **Builder (`BookingBuilder`):** Safely constructs and validates complex `Booking` objects with optional extras and membership details[cite: 270].
3. **Strategy (`PricingPolicy` & `RefundStrategy`):** Encapsulates interchangeable seasonal pricing rules (Standard, Ramadan Offer) and tiered refund policies (Full, Partial, No Refund)[cite: 270].
4. **Decorator (`PriceCalculatorDecorator`):** Dynamically stacks optional booking extras (Extra Bed, Airport Pickup, Late Checkout, Breakfast, Butler) onto the base room rate[cite: 270, 271].
5. **Adapter (`PaymentGateway`):** Wraps incompatible third-party payment SDKs (`PayFastClient` and `GlobalPayGateway`) behind a unified internal interface[cite: 271].
6. **State (`BookingState`):** Manages valid booking lifecycle transitions (`Pending`, `Confirmed`, `CheckedIn`, `CheckedOut`, `Cancelled`, `NoShow`)[cite: 271].
7. **Observer (`BookingSubject` & `BookingObserver`):** Decouples core booking logic from side effects by publishing events to Email, SMS, and Audit Log listeners[cite: 271].
8. **Command (`CommandHistory`):** Encapsulates state-changing operations (`CreateBooking`, `CheckIn`, `Checkout`, `CancelBooking`) with full multi-level **Undo/Redo** support.

---

## Project Structure

```text
HotelHub/
├── docs/
│   ├── part-a-diagnosis.md       # Detailed SOLID diagnosis of the 20 legacy issues
│   └── class-diagram.png         # UML class diagram (v1.0)
├── src/
│   ├── main/
│   │   ├── java/edu/najah/...    # Core application packages
│   │   └── resources/rooms.txt   # Initial room inventory data
│   └── test/
│       └── java/edu/najah/...    # JUnit 5 test suites
└── pom.xml                       # Maven build configuration
