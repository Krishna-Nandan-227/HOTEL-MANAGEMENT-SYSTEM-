import java.util.List;
import java.util.Locale;

public class Bill {
    private final Booking booking;
    private final double taxRate;

    public Bill(Booking booking, double taxRate) {
        if (booking == null) {
            throw new IllegalArgumentException("A bill requires a booking.");
        }
        if (taxRate < 0) {
            throw new IllegalArgumentException("Tax rate cannot be negative.");
        }
        this.booking = booking;
        this.taxRate = taxRate;
    }

    public double getRoomCharge() {
        return booking.getRoom().getCharge() * booking.getNights();
    }

    public double getServiceCharge() {
        double total = 0;
        for (ServiceOrder order : booking.getServiceOrders()) {
            total += order.getCharge();
        }
        return total;
    }

    public double getSubtotal() {
        return getRoomCharge() + getServiceCharge();
    }

    public double getTax() {
        return getSubtotal() * taxRate;
    }

    public double getTotal() {
        return getSubtotal() + getTax();
    }

    public String format() {
        StringBuilder text = new StringBuilder();
        text.append("\n--------------- FINAL BILL ---------------\n");
        text.append("Booking: ").append(booking.getBookingId()).append('\n');
        text.append("Customer: ").append(booking.getCustomer().getName()).append('\n');
        text.append("Room: ").append(booking.getRoom().getRoomNumber())
                .append(" (").append(booking.getRoom().getRoomType()).append(")\n");
        text.append("Nights: ").append(booking.getNights()).append('\n');
        text.append(String.format(Locale.US, "Room charge: $%.2f%n", getRoomCharge()));
        text.append("Services:\n");
        List<ServiceOrder> orders = booking.getServiceOrders();
        if (orders.isEmpty()) {
            text.append("  None\n");
        } else {
            for (ServiceOrder order : orders) {
                text.append(String.format(Locale.US, "  %s x %d: $%.2f%n",
                        order.getName(), order.getQuantity(), order.getCharge()));
            }
        }
        text.append(String.format(Locale.US, "Subtotal: $%.2f%n", getSubtotal()));
        text.append(String.format(Locale.US, "Tax (%.2f%%): $%.2f%n", taxRate * 100, getTax()));
        text.append(String.format(Locale.US, "Total: $%.2f%n", getTotal()));
        text.append("-------------------------------------------");
        return text.toString();
    }
}
