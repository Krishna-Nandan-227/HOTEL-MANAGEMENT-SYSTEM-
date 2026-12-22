public class DeluxeRoom extends Room {
    private static final double NIGHTLY_RATE = 160.00;

    public DeluxeRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public String getRoomType() {
        return "Deluxe";
    }

    @Override
    public double getNightlyRate() {
        return NIGHTLY_RATE;
    }
}
