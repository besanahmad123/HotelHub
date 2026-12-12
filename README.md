# HotelHub – Hotel Management System

## Project Overview

HotelHub is a console-based hotel management system developed using Java 17, Maven, and JUnit 5.

The system manages:

- Room inventory
- Guest bookings
- Dynamic pricing
- Payments and refunds
- Housekeeping operations
- Notifications and auditing

The project is a complete architectural refactoring of a legacy monolithic codebase into a modular system applying SOLID principles and modern design patterns.

---

## Technologies

- Java 17
- Maven
- JUnit 5
- Git & GitHub

---

## Design Patterns Implemented

### 1. Factory Method
Used for room creation.

Classes:
- RoomCreator
- SingleRoomCreator
- DoubleRoomCreator
- SuiteRoomCreator

### 2. Builder
Used for constructing Booking objects safely.

Classes:
- BookingBuilder

### 3. Strategy
Used for pricing and refund policies.

Classes:
- PricingPolicy
- StandardPricingPolicy
- RamadanOfferPolicy
- RefundStrategy
- FullRefundStrategy
- PartialRefundStrategy
- NoRefundStrategy

### 4. Decorator
Used for optional booking extras.

Classes:
- PriceCalculatorDecorator
- ExtraBedDecorator
- AirportPickupDecorator
- LateCheckoutDecorator

### 5. Adapter
Used to integrate external payment providers.

Classes:
- PayFastAdapter
- GlobalPayAdapter
- PaymentGateway

### 6. State
Used to manage booking lifecycle transitions.

Classes:
- BookingState
- PendingState
- ConfirmedState
- CheckedInState
- CheckedOutState
- CancelledState
- NoShowState

### 7. Observer
Used for notifications and audit logging.

Classes:
- BookingSubject
- BookingObserver
- EmailNotification
- SMSNotification
- AuditLogObserver

### 8. Command
Used to support Undo/Redo functionality.

Classes:
- BookingCommand
- CreateBookingCommand
- CheckInCommand
- CheckOutCommand
- CancelBookingCommand
- CommandHistory

---

## SOLID Principles

The redesigned system applies:

- Single Responsibility Principle (SRP)
- Open/Closed Principle (OCP)
- Liskov Substitution Principle (LSP)
- Interface Segregation Principle (ISP)
- Dependency Inversion Principle (DIP)

---

## Testing

The system was validated using automated JUnit 5 tests.

### Test Results

- Tests Run: 56
- Failures: 0
- Errors: 0
- Skipped: 0
- Build Status: BUILD SUCCESS

Run all tests:

```bash
mvn test
```

---

## Project Structure

```text
HotelHub
│
├── docs
├── legacy-hotel
├── src
│   ├── main
│   │   └── java
│   │       └── edu.najah
│   │           ├── app
│   │           ├── audit
│   │           ├── builder
│   │           ├── command
│   │           ├── factory
│   │           ├── model
│   │           ├── notification
│   │           ├── payment
│   │           ├── pricing
│   │           ├── repository
│   │           ├── service
│   │           └── state
│   │
│   └── test
│
├── rooms.txt
└── pom.xml
```

---

## Team Members

- Besan Ahmad
- Sama Thahir
- Ranad Nasser

---

## Build Verification

Latest verification:

```text
Tests run: 56
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## Academic Note

This project was developed for the Advanced Software Engineering course and demonstrates software architecture, refactoring, SOLID principles, design patterns, testing, and collaborative development using GitHub.
