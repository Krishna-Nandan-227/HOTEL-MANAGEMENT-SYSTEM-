import java.util.*;

/** A small console hotel management application. */
public class HotelManagementSystem {
    static final Scanner IN = new Scanner(System.in);
    static final Map<Integer, Room> rooms = new LinkedHashMap<>();
    static final Map<String, Customer> customers = new LinkedHashMap<>();
    static final Map<String, Booking> bookings = new LinkedHashMap<>();
    static int nextCustomer = 1, nextBooking = 1;

    record Room(int number, String type, double rate, boolean[] occupied) {
        Room(int number, String type, double rate) { this(number, type, rate, new boolean[]{false}); }
        boolean isOccupied() { return occupied[0]; }
        void setOccupied(boolean value) { occupied[0] = value; }
    }
    record Customer(String id, String name, String phone) {}
    record Booking(String id, Customer customer, Room room, int nights) {}

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Hotel Management System ===");
            System.out.println("1 Add room  2 View rooms  3 Register customer");
            System.out.println("4 Book room  5 View bookings  6 Check out  0 Exit");
            switch (read("Choose: ")) {
                case "1" -> addRoom();
                case "2" -> viewRooms();
                case "3" -> addCustomer();
                case "4" -> bookRoom();
                case "5" -> viewBookings();
                case "6" -> checkout();
                case "0" -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    static void addRoom() {
        int number = number("Room number: ");
        if (rooms.containsKey(number)) { System.out.println("Room already exists."); return; }
        String type = read("Type (Standard/Deluxe/Suite): ");
        double rate = number("Nightly rate: ");
        rooms.put(number, new Room(number, type, rate));
        System.out.println("Room added.");
    }

    static void viewRooms() {
        if (rooms.isEmpty()) { System.out.println("No rooms."); return; }
        rooms.values().forEach(r -> System.out.printf("%d | %s | %.2f | %s%n", r.number(), r.type(), r.rate(),
                r.isOccupied() ? "Booked" : "Available"));
    }

    static void addCustomer() {
        String id = "C" + String.format("%03d", nextCustomer++);
        Customer customer = new Customer(id, read("Name: "), read("Phone: "));
        customers.put(id, customer);
        System.out.println("Customer registered: " + id);
    }

    static void bookRoom() {
        if (customers.isEmpty() || rooms.isEmpty()) { System.out.println("Add a customer and room first."); return; }
        String customerId = read("Customer ID: ");
        Customer customer = customers.get(customerId);
        Room room = rooms.get(number("Room number: "));
        int nights = number("Nights: ");
        if (customer == null || room == null) { System.out.println("Customer or room not found."); return; }
        if (room.isOccupied()) { System.out.println("Room is already booked."); return; }
        String id = "B" + String.format("%03d", nextBooking++);
        bookings.put(id, new Booking(id, customer, room, nights));
        room.setOccupied(true);
        System.out.println("Booking created: " + id);
    }

    static void viewBookings() {
        if (bookings.isEmpty()) { System.out.println("No bookings."); return; }
        bookings.values().forEach(b -> System.out.printf("%s | %s | room %d | %d night(s)%n", b.id(),
                b.customer().name(), b.room().number(), b.nights()));
    }

    static void checkout() {
        Booking booking = bookings.get(read("Booking ID: "));
        if (booking == null) { System.out.println("Booking not found."); return; }
        double total = booking.nights() * booking.room().rate();
        booking.room().setOccupied(false);
        bookings.remove(booking.id());
        System.out.printf("Checked out. Total: %.2f%n", total);
    }

    static String read(String prompt) { System.out.print(prompt); return IN.nextLine().trim(); }
    static int number(String prompt) {
        while (true) try { return Integer.parseInt(read(prompt)); }
        catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
    }
}
