public class SuiteRoom extends Room {
    private static final double NIGHTLY_RATE = 250.00;

    public SuiteRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public String getRoomType() {
        return "Suite";
    }

    @Override
    public double getNightlyRate() {
        return NIGHTLY_RATE;
    }
}
