package bg.sofia.uni.fmi.mjt.tavern.event;

public record Pay(String guest, int amount) implements Event {
    public Pay {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Invalid guest!");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount!");
        }
    }
}
