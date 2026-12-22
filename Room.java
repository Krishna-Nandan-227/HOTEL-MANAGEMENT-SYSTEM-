public abstract class Room implements Billable {
    private String roomNumber;
    private boolean available;

    protected Room(String roomNumber) {
        setRoomNumber(roomNumber);
        this.available = true;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()
                || roomNumber.contains("|") || roomNumber.contains("\n")) {
            throw new IllegalArgumentException("Room number must be non-empty and cannot contain |.");
        }
        this.roomNumber = roomNumber.trim();
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract String getRoomType();

    public abstract double getNightlyRate();

    @Override
    public double getCharge() {
        return getNightlyRate();
    }
}
