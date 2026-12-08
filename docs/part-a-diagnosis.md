# Part A: Legacy System Diagnosis

| # | File / Method | Problem | Principle / Smell | Consequence |
|---|---|---|---|---|
| 1 | HotelManager | The class handles booking, pricing, emailing, reports, housekeeping and database operations together | SRP (God Class) | Difficult to maintain, test and modify |
| 2 | HotelManager fields | Dependencies are created directly using new MySqlDatabase() and new EmailSender() | DIP Violation | Difficult to replace implementations and unit test |
| 3 | bookRoom() | Uses instanceof MaintenanceRoom to determine room behavior | OCP Violation | New room types require modifying existing code |
| 4 | bookRoom() | Uses switch(roomType) for pricing calculation | OCP Violation | Adding room types requires changing pricing logic |
| 5 | Room.price / bookRoom() | Money is stored and calculated using double | Precision Problem | Produces inaccurate financial calculations |