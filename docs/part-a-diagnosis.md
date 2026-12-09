# Part A: Legacy System Diagnosis

| # | File / Method | Problem | Principle / Smell | Consequence |
|---|---|---|---|---|
| 1 | HotelManager | The class handles booking, pricing, emailing, reports, housekeeping and database operations together | SRP (God Class) | Difficult to maintain, test and modify |
| 2 | HotelManager fields | Dependencies are created directly using new MySqlDatabase() and new EmailSender() | DIP Violation | Difficult to replace implementations and unit test |
| 3 | bookRoom() | Uses instanceof MaintenanceRoom to determine room behavior | OCP Violation | New room types require modifying existing code |
| 4 | bookRoom() | Uses switch(roomType) for pricing calculation | OCP Violation | Adding room types requires changing pricing logic |
| 5 | Room.price / bookRoom() | Money is stored and calculated using double | Precision Problem | Produces inaccurate financial calculations |
| 6 | MaintenanceRoom | MaintenanceRoom extends Room but throws exceptions from getPrice() and setPrice() instead of behaving like a normal Room | LSP Violation | Code expecting a Room may fail when it receives a MaintenanceRoom object |
| 7 | HousekeepingStaff / HotelService | HousekeepingStaff is forced to implement methods such as bookRoom(), cancelBooking() and sendPromotionalEmails() even though they are not part of housekeeping responsibilities | ISP Violation | The class contains empty methods and UnsupportedOperationExceptions, making the design harder to maintain |
| 8 | bookings field / cancelBooking() / isBooked() | Booking information is stored as a comma-separated String instead of a Booking object | Primitive Obsession | The code relies on string parsing and array indexes, making it fragile and difficult to extend |
| 9 | bookRoom() | Membership information is encoded inside the guest name using the prefix "VIP:" | OCP Violation, Primitive Obsession | Adding new membership levels requires modifying the pricing logic and mixes unrelated information with the guest name |
| 10 | bookRoom() | Business rules depend directly on LocalDate.now() | Hidden Dependency / Poor Testability | Seasonal pricing cannot be tested easily because the result depends on the current system date |
| 11 | bookRoom() | Business rules use hard-coded numeric values such as 1.20, 0.90, 0.85 and 1.16 directly in the code | Magic Numbers | Business rules are unclear and changing them requires searching through the code |
| 12 | bookRoom() / cancelBooking() | Errors are handled using console messages and return values such as -1 instead of exceptions | Poor Error Handling | Errors can be ignored by callers and become harder to handle correctly |
| 13 | Room.type | Room type is stored as String values such as "SINGLE" and "SUITE" instead of a dedicated enum | Primitive Obsession | String values are error-prone and make the system harder to validate and extend |
| 14 | Room.clean | The clean field is public and can be modified directly by any class | Encapsulation Violation | Room state can be changed from anywhere, making the system harder to control and maintain |
| 15 | Room.setPrice() | Room prices can be changed freely without validation or business rules | Weak Encapsulation | Invalid or unexpected prices may be introduced into the system |
| 16 | HotelService | The interface combines booking, housekeeping, reporting and marketing responsibilities in one contract | ISP Violation (Fat Interface) | Classes are forced to implement methods they do not need, resulting in empty methods and UnsupportedOperationExceptions |
| 17 | MySqlDatabase.selectAll() | The internal TABLE list is returned directly instead of a protected copy | Encapsulation Violation | External classes can modify database contents without using database methods |
| 18 | MySqlDatabase | Booking data is stored as plain Strings instead of Booking objects | Primitive Obsession / Weak Data Model | The system relies on manual string parsing, making the code fragile and difficult to extend |