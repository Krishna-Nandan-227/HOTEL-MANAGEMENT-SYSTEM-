public class StandardRoom extends Room {
    private static final double NIGHTLY_RATE = 100.00;

    public StandardRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public String getRoomType() {
        return "Standard";
    }

    @Override
    public double getNightlyRate() {
        return NIGHTLY_RATE;
    }
}
