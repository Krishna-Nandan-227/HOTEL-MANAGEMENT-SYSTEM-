# Hotel Management System

A beginner-friendly, menu-driven hotel management project written in Core Java. It uses in-memory collections while the program is running and saves its data to simple text files between runs.

## Abstract

The Hotel Management System helps a small hotel manage rooms, customers, and bookings from a console menu. Staff can add rooms, register customers, check availability, create and find bookings, check guests in and out, add food or other services, cancel eligible bookings, and print a final bill with tax. The project demonstrates object-oriented programming, collections, custom exceptions, input validation, and file handling without frameworks or a database.

## Objectives

- Model rooms, customers, bookings, service orders, and bills as Java classes.
- Apply encapsulation, inheritance, abstraction, overriding, and overloading.
- Manage related data with `ArrayList` and `HashMap`.
- Validate console input and report unavailable-room errors clearly.
- Persist rooms, customers, bookings, and service orders in text files.

## Class design

```text
HotelManagementSystem --> HotelService
HotelManagementSystem --> InputHelper
HotelService --> FileDataStore
HotelService --> Room (0..*)
HotelService --> Customer (0..*)
HotelService --> Booking (0..*)
Booking --> Customer (1)
Booking --> Room (1)
Booking --> ServiceOrder (0..*)
Booking --> Bill (generated at checkout)
Room <|-- StandardRoom
Room <|-- DeluxeRoom
Room <|-- SuiteRoom
Billable <|.. Room
RoomNotAvailableException (thrown by HotelService)
BookingStatus (booking lifecycle)
```

### Main class responsibilities

| Class | Responsibility |
|---|---|
| `HotelManagementSystem` | Runs the console menu and connects user actions to the service layer. |
| `HotelService` | Applies hotel rules and manages room, customer, and booking collections. |
| `Room` | Abstract base class for a numbered room with availability and a nightly rate. |
| `StandardRoom`, `DeluxeRoom`, `SuiteRoom` | Supply the room type and nightly rate using overridden methods. |
| `Billable` | Common interface for objects that provide a charge. |
| `Customer` | Stores a customer's ID, name, and phone number. |
| `Booking` | Links a customer and room, tracks booking status, nights, and ordered services. |
| `BookingStatus` | Defines the booking lifecycle: booked, checked in, checked out, or cancelled. |
| `ServiceOrder` | Stores one food or extra-service order and calculates its charge. |
| `Bill` | Calculates room and service charges, tax, and the final total. |
| `FileDataStore` | Reads and writes the plain-text data files. |
| `InputHelper` | Repeats prompts until the user enters valid values. |
| `RoomNotAvailableException` | Reports an attempt to book a room that is not available. |

This version intentionally uses a simple availability model: a room can have at most one active booking, and bookings do not have date ranges. Cancelling is allowed only before check-in. The final bill is generated at checkout. Text fields cannot contain the `|` delimiter used in the data files.

## Compile and run

Install a JDK and make sure `java` and `javac` are available on your command line. In PowerShell, from this project folder:

```powershell
javac *.java
java HotelManagementSystem
```

The program creates a `hotel-data` folder in the current directory. It stores data in `rooms.txt`, `customers.txt`, `bookings.txt`, and `services.txt`. Keep these files if you want to retain data between runs.

## Sample session

The exact IDs and menu spacing may vary. A short example:

```text
=== Hotel Management System ===
1. Add room
2. View rooms
...
0. Exit
Choose an option: 1
Room type (1-Standard, 2-Deluxe, 3-Suite): 1
Room number: 101
Room added successfully.

Choose an option: 4
Customer name: Alex Morgan
Phone number: 5551234567
Customer registered. ID: C001

Choose an option: 6
Customer ID: C001
Room number: 101
Number of nights: 2
Booking created. ID: B001

Choose an option: 9
Booking ID: B001
1. Breakfast ($15.00)
2. Lunch ($20.00)
3. Dinner ($25.00)
4. Laundry ($10.00)
5. Airport transfer ($35.00)
Service choice: 1
Quantity: 2
Service added.

Choose an option: 8
Booking ID: B001
Guest checked in.

Choose an option: 9
Booking ID: B001
Service choice: 4
Quantity: 1
Service added.

Choose an option: 10
Booking ID: B001
Guest checked out.
--------------- FINAL BILL ---------------
Booking: B001
Customer: Alex Morgan
Room: 101 (Standard)
Nights: 2
Room charge: $200.00
Services:
  Breakfast x 2: $30.00
  Laundry x 1: $10.00
Subtotal: $240.00
Tax (10.00%): $24.00
Total: $264.00
-------------------------------------------
```

## OOP concepts in the project

| Concept | Where it is used |
|---|---|
| Classes and objects | `Room`, `Customer`, `Booking`, `ServiceOrder`, and `Bill` model objects used by `HotelService`. |
| Encapsulation | Model fields are private and accessed or changed through getters and validated setters. |
| Inheritance | `StandardRoom`, `DeluxeRoom`, and `SuiteRoom` extend the abstract `Room` class. |
| Polymorphism: overriding | Each room subclass overrides `getRoomType()` and `getNightlyRate()`. Billing works with a `Room` reference. |
| Polymorphism: overloading | `HotelService.searchBookings(String)` and `searchBookings(String, BookingStatus)` offer general and status-filtered search. |
| Abstraction: abstract class | `Room` defines shared room state and abstract room-specific methods. |
| Abstraction: interface | `Billable` requires a charge calculation; `Room` implements it. |
| Collections | `HotelService` uses `ArrayList<Room>` and maps customer and booking IDs to objects with `HashMap`. |
| Exception handling | `RoomNotAvailableException` represents a business-rule failure when booking an occupied room. |
| File handling | `FileDataStore` loads and saves pipe-delimited text records using `java.nio.file`. |
| Input validation | `InputHelper` validates choices, numbers, names, phone values, and the text-file delimiter. |

## Viva questions and answers

1. **Why is `Room` abstract?**  
   All rooms share a number and availability, but a concrete room type must provide its own name and nightly rate.

2. **How is inheritance used?**  
   `StandardRoom`, `DeluxeRoom`, and `SuiteRoom` reuse the common state and behavior in `Room`.

3. **What is method overriding in this project?**  
   Each room subclass provides its own implementation of `getRoomType()` and `getNightlyRate()`.

4. **Where is method overloading demonstrated?**  
   `HotelService` has two `searchBookings` methods: one searches all bookings and another also filters by status.

5. **How does the `Billable` interface help?**  
   It defines a common `getCharge()` operation so billing-related code can work with chargeable objects consistently.

6. **Why are model fields private?**  
   Private fields protect an object's state; getters and validated setters provide controlled access.

7. **Why are both an `ArrayList` and `HashMap` used?**  
   The room list makes it easy to display and filter all rooms. Maps provide direct lookup of customers and bookings by ID.

8. **When is `RoomNotAvailableException` thrown?**  
   When a booking is attempted for a room that is already occupied or otherwise unavailable.

9. **How is data saved without a database?**  
   `FileDataStore` writes pipe-delimited text records to files and reads them again when the program starts.

10. **When does a room become available again?**  
    It becomes available when its booking is checked out or cancelled before check-in.
