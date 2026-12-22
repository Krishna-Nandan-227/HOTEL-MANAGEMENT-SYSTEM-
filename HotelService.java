import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HotelService {
    private static final double TAX_RATE = 0.10;
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String CUSTOMERS_FILE = "customers.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String SERVICES_FILE = "services.txt";

    private final ArrayList<Room> rooms;
    private final HashMap<String, Customer> customers;
    private final HashMap<String, Booking> bookings;
    private final FileDataStore dataStore;

    public HotelService(FileDataStore dataStore) throws IOException {
        if (dataStore == null) {
            throw new IllegalArgumentException("A data store is required.");
        }
        this.dataStore = dataStore;
        this.rooms = new ArrayList<Room>();
        this.customers = new HashMap<String, Customer>();
        this.bookings = new HashMap<String, Booking>();
        loadData();
    }

    public void addRoom(Room room) throws IOException {
        if (room == null) {
            throw new IllegalArgumentException("Room is required.");
        }
        if (findRoom(room.getRoomNumber()) != null) {
            throw new IllegalArgumentException("Room number already exists.");
        }
        rooms.add(room);
        saveRooms();
    }

    public List<Room> getRooms() {
        return new ArrayList<Room>(rooms);
    }

    public List<Room> findAvailableRooms() {
        return findAvailableRooms(null);
    }

    public List<Room> findAvailableRooms(String roomType) {
        ArrayList<Room> availableRooms = new ArrayList<Room>();
        for (Room room : rooms) {
            if (room.isAvailable()
                    && (roomType == null || room.getRoomType().equalsIgnoreCase(roomType))) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public Customer registerCustomer(String name, String phoneNumber) throws IOException {
        String customerId = nextId("C", customers.keySet());
        Customer customer = new Customer(customerId, name, phoneNumber);
        customers.put(customerId, customer);
        saveCustomers();
        return customer;
    }

    public List<Customer> getCustomers() {
        return new ArrayList<Customer>(customers.values());
    }

    public Booking createBooking(String customerId, String roomNumber, int nights)
            throws IOException, RoomNotAvailableException {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer ID was not found.");
        }
        Room room = findRoom(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room number was not found.");
        }
        if (!room.isAvailable()) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is not available.");
        }

        Booking booking = new Booking(nextId("B", bookings.keySet()), customer, room, nights);
        bookings.put(booking.getBookingId(), booking);
        room.setAvailable(false);
        saveAll();
        return booking;
    }

    public Booking checkIn(String bookingId) throws IOException {
        Booking booking = requireBooking(bookingId);
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new IllegalStateException("Only a booked reservation can be checked in.");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        saveBookings();
        return booking;
    }

    public Bill checkOut(String bookingId) throws IOException {
        Booking booking = requireBooking(bookingId);
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new IllegalStateException("The guest must be checked in before checkout.");
        }
        Bill bill = new Bill(booking, TAX_RATE);
        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.getRoom().setAvailable(true);
        saveAll();
        return bill;
    }

    public void addService(String bookingId, String serviceName, int quantity, double unitPrice)
            throws IOException {
        Booking booking = requireBooking(bookingId);
        booking.addServiceOrder(new ServiceOrder(serviceName, quantity, unitPrice));
        saveServices();
    }

    public void cancelBooking(String bookingId) throws IOException {
        Booking booking = requireBooking(bookingId);
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new IllegalStateException("Only a booking that has not checked in can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.getRoom().setAvailable(true);
        saveAll();
    }

    public Booking getBooking(String bookingId) {
        return requireBooking(bookingId);
    }

    public List<Booking> searchBookings(String query) {
        return searchBookings(query, null);
    }

    public List<Booking> searchBookings(String query, BookingStatus status) {
        String cleanedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        ArrayList<Booking> matches = new ArrayList<Booking>();
        for (Booking booking : bookings.values()) {
            boolean matchesQuery = cleanedQuery.isEmpty()
                    || booking.getBookingId().toLowerCase(Locale.ROOT).contains(cleanedQuery)
                    || booking.getCustomer().getName().toLowerCase(Locale.ROOT).contains(cleanedQuery)
                    || booking.getRoom().getRoomNumber().toLowerCase(Locale.ROOT).contains(cleanedQuery);
            boolean matchesStatus = status == null || booking.getStatus() == status;
            if (matchesQuery && matchesStatus) {
                matches.add(booking);
            }
        }
        return matches;
    }

    private Booking requireBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking ID was not found.");
        }
        return booking;
    }

    private Room findRoom(String roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber().equalsIgnoreCase(roomNumber)) {
                return room;
            }
        }
        return null;
    }

    private String nextId(String prefix, Iterable<String> existingIds) {
        int largest = 0;
        for (String id : existingIds) {
            if (id.startsWith(prefix)) {
                try {
                    largest = Math.max(largest, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException exception) {
                    throw new IllegalStateException("Stored ID has an invalid format: " + id, exception);
                }
            }
        }
        return String.format(Locale.ROOT, "%s%03d", prefix, largest + 1);
    }

    private void loadData() throws IOException {
        loadRooms();
        loadCustomers();
        loadBookings();
        loadServices();
        for (Booking booking : bookings.values()) {
            if (booking.getStatus() == BookingStatus.BOOKED
                    || booking.getStatus() == BookingStatus.CHECKED_IN) {
                booking.getRoom().setAvailable(false);
            }
        }
    }

    private void loadRooms() throws IOException {
        for (String[] row : readRows(ROOMS_FILE, 2)) {
            String type = row[0];
            String number = row[1];
            Room room;
            if ("Standard".equals(type)) {
                room = new StandardRoom(number);
            } else if ("Deluxe".equals(type)) {
                room = new DeluxeRoom(number);
            } else if ("Suite".equals(type)) {
                room = new SuiteRoom(number);
            } else {
                throw new IOException("Unknown room type in " + ROOMS_FILE + ": " + type);
            }
            if (findRoom(number) != null) {
                throw new IOException("Duplicate room number in " + ROOMS_FILE + ": " + number);
            }
            rooms.add(room);
        }
    }

    private void loadCustomers() throws IOException {
        for (String[] row : readRows(CUSTOMERS_FILE, 3)) {
            Customer customer = new Customer(row[0], row[1], row[2]);
            if (customers.put(customer.getCustomerId(), customer) != null) {
                throw new IOException("Duplicate customer ID in " + CUSTOMERS_FILE + ": " + row[0]);
            }
        }
    }

    private void loadBookings() throws IOException {
        Map<String, Room> roomsByNumber = new HashMap<String, Room>();
        for (Room room : rooms) {
            roomsByNumber.put(room.getRoomNumber(), room);
        }
        for (String[] row : readRows(BOOKINGS_FILE, 5)) {
            Customer customer = customers.get(row[1]);
            Room room = roomsByNumber.get(row[2]);
            if (customer == null || room == null) {
                throw new IOException("Booking refers to a missing customer or room: " + row[0]);
            }
            try {
                Booking booking = new Booking(row[0], customer, room,
                        Integer.parseInt(row[3]), BookingStatus.valueOf(row[4]));
                if (bookings.put(booking.getBookingId(), booking) != null) {
                    throw new IOException("Duplicate booking ID in " + BOOKINGS_FILE + ": " + row[0]);
                }
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid booking record in " + BOOKINGS_FILE + ": " + row[0], exception);
            }
        }
    }

    private void loadServices() throws IOException {
        for (String[] row : readRows(SERVICES_FILE, 4)) {
            Booking booking = bookings.get(row[0]);
            if (booking == null) {
                throw new IOException("Service refers to a missing booking: " + row[0]);
            }
            try {
                booking.restoreServiceOrder(new ServiceOrder(row[1], Integer.parseInt(row[2]),
                        Double.parseDouble(row[3])));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid service record for booking: " + row[0], exception);
            }
        }
    }

    private List<String[]> readRows(String fileName, int columnCount) throws IOException {
        List<String> lines = dataStore.readRecords(fileName);
        ArrayList<String[]> rows = new ArrayList<String[]>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] row = line.split("\\|", -1);
            if (row.length != columnCount) {
                throw new IOException("Invalid record at " + fileName + ":" + (index + 1));
            }
            rows.add(row);
        }
        return rows;
    }

    private void saveRooms() throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        for (Room room : rooms) {
            lines.add(room.getRoomType() + "|" + room.getRoomNumber());
        }
        dataStore.writeRecords(ROOMS_FILE, lines);
    }

    private void saveCustomers() throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        for (Customer customer : customers.values()) {
            lines.add(customer.getCustomerId() + "|" + customer.getName() + "|"
                    + customer.getPhoneNumber());
        }
        dataStore.writeRecords(CUSTOMERS_FILE, lines);
    }

    private void saveBookings() throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        for (Booking booking : bookings.values()) {
            lines.add(booking.getBookingId() + "|" + booking.getCustomer().getCustomerId() + "|"
                    + booking.getRoom().getRoomNumber() + "|" + booking.getNights() + "|"
                    + booking.getStatus().name());
        }
        dataStore.writeRecords(BOOKINGS_FILE, lines);
    }

    private void saveServices() throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        for (Booking booking : bookings.values()) {
            for (ServiceOrder order : booking.getServiceOrders()) {
                lines.add(booking.getBookingId() + "|" + order.getName() + "|"
                        + order.getQuantity() + "|" + order.getUnitPrice());
            }
        }
        dataStore.writeRecords(SERVICES_FILE, lines);
    }

    private void saveAll() throws IOException {
        saveRooms();
        saveBookings();
        saveServices();
    }
}
