import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Booking {
    private String bookingId;
    private Customer customer;
    private Room room;
    private int nights;
    private BookingStatus status;
    private final ArrayList<ServiceOrder> serviceOrders;

    public Booking(String bookingId, Customer customer, Room room, int nights) {
        this(bookingId, customer, room, nights, BookingStatus.BOOKED);
    }

    public Booking(String bookingId, Customer customer, Room room, int nights, BookingStatus status) {
        setBookingId(bookingId);
        setCustomer(customer);
        setRoom(room);
        setNights(nights);
        setStatus(status);
        this.serviceOrders = new ArrayList<ServiceOrder>();
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty() || bookingId.contains("|")) {
            throw new IllegalArgumentException("Booking ID is required.");
        }
        this.bookingId = bookingId.trim();
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("A booking requires a customer.");
        }
        this.customer = customer;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("A booking requires a room.");
        }
        this.room = room;
    }

    public int getNights() {
        return nights;
    }

    public void setNights(int nights) {
        if (nights < 1) {
            throw new IllegalArgumentException("Number of nights must be at least 1.");
        }
        this.nights = nights;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status is required.");
        }
        this.status = status;
    }

    public List<ServiceOrder> getServiceOrders() {
        return Collections.unmodifiableList(serviceOrders);
    }

    public void addServiceOrder(ServiceOrder serviceOrder) {
        if (serviceOrder == null) {
            throw new IllegalArgumentException("Service order is required.");
        }
        if (status == BookingStatus.CHECKED_OUT || status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Services cannot be added to a closed booking.");
        }
        serviceOrders.add(serviceOrder);
    }

    void restoreServiceOrder(ServiceOrder serviceOrder) {
        if (serviceOrder == null) {
            throw new IllegalArgumentException("Service order is required.");
        }
        serviceOrders.add(serviceOrder);
    }
}
