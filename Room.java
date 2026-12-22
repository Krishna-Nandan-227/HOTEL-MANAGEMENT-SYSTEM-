public class Room {
    final int number;
    final String type;
    final double rate;
    boolean occupied;

    Room(int number, String type, double rate) {
        this.number = number;
        this.type = type;
        this.rate = rate;
    }
}
