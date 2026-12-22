import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class HotelManagementSystem {
    private final HotelService hotelService;
    private final InputHelper input;

    public HotelManagementSystem(HotelService hotelService, InputHelper input) {
        this.hotelService = hotelService;
        this.input = input;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            HotelService service = new HotelService(new FileDataStore("hotel-data"));
            HotelManagementSystem application =
                    new HotelManagementSystem(service, new InputHelper(scanner));
            application.run();
        } catch (IOException exception) {
            System.err.println("Could not load or save hotel data: " + exception.getMessage());
        }
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choose an option: ", 0, 12);
            try {
                switch (choice) {
                    case 1:
                        addRoom();
                        break;
                    case 2:
                        viewRooms();
                        break;
                    case 3:
                        checkAvailability();
                        break;
                    case 4:
                        registerCustomer();
                        break;
                    case 5:
                        viewCustomers();
                        break;
                    case 6:
                        createBooking();
                        break;
                    case 7:
                        searchBookings();
                        break;
                    case 8:
                        checkIn();
                        break;
                    case 9:
                        orderService();
                        break;
                    case 10:
                        checkOut();
                        break;
                    case 11:
                        cancelBooking();
                        break;
                    case 12:
                        viewBookings();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Choose a menu option from 0 to 12.");
                }
            } catch (RoomNotAvailableException | IllegalArgumentException
                     | IllegalStateException | IOException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("=== Hotel Management System ===");
        System.out.println("1. Add room");
        System.out.println("2. View rooms");
        System.out.println("3. Check room availability");
        System.out.println("4. Register customer");
        System.out.println("5. View customers");
        System.out.println("6. Book a room");
        System.out.println("7. Search bookings");
        System.out.println("8. Check in");
        System.out.println("9. Order food or extra service");
        System.out.println("10. Check out and generate final bill");
        System.out.println("11. Cancel booking");
        System.out.println("12. View all bookings");
        System.out.println("0. Exit");
    }

    private void addRoom() throws IOException {
        System.out.println("1. Standard ($100.00/night)");
        System.out.println("2. Deluxe ($160.00/night)");
        System.out.println("3. Suite ($250.00/night)");
        int type = input.readInt("Room type: ", 1, 3);
        String number = input.readText("Room number: ");
        Room room;
        if (type == 1) {
            room = new StandardRoom(number);
        } else if (type == 2) {
            room = new DeluxeRoom(number);
        } else {
            room = new SuiteRoom(number);
        }
        hotelService.addRoom(room);
        System.out.println("Room added successfully.");
    }

    private void viewRooms() {
        List<Room> rooms = hotelService.getRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms have been added.");
            return;
        }
        for (Room room : rooms) {
            printRoom(room);
        }
    }

    private void checkAvailability() {
        System.out.println("1. All room types");
        System.out.println("2. Standard");
        System.out.println("3. Deluxe");
        System.out.println("4. Suite");
        int choice = input.readInt("Filter: ", 1, 4);
        String roomType = choice == 1 ? null : roomTypeForChoice(choice - 1);
        List<Room> rooms = hotelService.findAvailableRooms(roomType);
        if (rooms.isEmpty()) {
            System.out.println("No matching rooms are currently available.");
            return;
        }
        for (Room room : rooms) {
            printRoom(room);
        }
    }

    private void registerCustomer() throws IOException {
        String name = input.readText("Customer name: ");
        String phone = input.readText("Phone number: ");
        Customer customer = hotelService.registerCustomer(name, phone);
        System.out.println("Customer registered. ID: " + customer.getCustomerId());
    }

    private void viewCustomers() {
        List<Customer> customers = hotelService.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers have been registered.");
            return;
        }
        for (Customer customer : customers) {
            System.out.println(customer.getCustomerId() + " | " + customer.getName()
                    + " | " + customer.getPhoneNumber());
        }
    }

    private void createBooking() throws IOException, RoomNotAvailableException {
        String customerId = input.readText("Customer ID: ");
        String roomNumber = input.readText("Room number: ");
        int nights = input.readPositiveInt("Number of nights: ");
        Booking booking = hotelService.createBooking(customerId, roomNumber, nights);
        System.out.println("Booking created. ID: " + booking.getBookingId());
    }

    private void searchBookings() {
        String query = input.readText("Booking ID, customer name, or room number: ");
        List<Booking> matches = hotelService.searchBookings(query);
        if (matches.isEmpty()) {
            System.out.println("No matching bookings found.");
            return;
        }
        for (Booking booking : matches) {
            printBooking(booking);
        }
    }

    private void checkIn() throws IOException {
        String bookingId = input.readText("Booking ID: ");
        hotelService.checkIn(bookingId);
        System.out.println("Guest checked in.");
    }

    private void orderService() throws IOException {
        String bookingId = input.readText("Booking ID: ");
        System.out.println("1. Breakfast ($15.00)");
        System.out.println("2. Lunch ($20.00)");
        System.out.println("3. Dinner ($25.00)");
        System.out.println("4. Laundry ($10.00)");
        System.out.println("5. Airport transfer ($35.00)");
        int choice = input.readInt("Service choice: ", 1, 5);
        int quantity = input.readPositiveInt("Quantity: ");
        String[] names = {"Breakfast", "Lunch", "Dinner", "Laundry", "Airport transfer"};
        double[] prices = {15.00, 20.00, 25.00, 10.00, 35.00};
        hotelService.addService(bookingId, names[choice - 1], quantity, prices[choice - 1]);
        System.out.println("Service added.");
    }

    private void checkOut() throws IOException {
        String bookingId = input.readText("Booking ID: ");
        Bill bill = hotelService.checkOut(bookingId);
        System.out.println("Guest checked out.");
        System.out.println(bill.format());
    }

    private void cancelBooking() throws IOException {
        String bookingId = input.readText("Booking ID: ");
        hotelService.cancelBooking(bookingId);
        System.out.println("Booking cancelled.");
    }

    private void viewBookings() {
        List<Booking> bookings = hotelService.searchBookings("");
        if (bookings.isEmpty()) {
            System.out.println("No bookings have been created.");
            return;
        }
        for (Booking booking : bookings) {
            printBooking(booking);
        }
    }

    private void printRoom(Room room) {
        System.out.printf(Locale.US, "%s | %s | $%.2f/night | %s%n",
                room.getRoomNumber(), room.getRoomType(), room.getNightlyRate(),
                room.isAvailable() ? "Available" : "Occupied");
    }

    private void printBooking(Booking booking) {
        System.out.println(booking.getBookingId() + " | " + booking.getCustomer().getName()
                + " | Room " + booking.getRoom().getRoomNumber()
                + " | " + booking.getNights() + " night(s) | " + booking.getStatus());
    }

    private String roomTypeForChoice(int choice) {
        if (choice == 1) {
            return "Standard";
        }
        if (choice == 2) {
            return "Deluxe";
        }
        return "Suite";
    }
}
