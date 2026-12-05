package bg.sofia.uni.fmi.mjt.tavern.event;

public record Drink(String guest, int rakias) implements Event {
    public Drink {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Invalid guest!");
        }

        if (rakias <= 0) {
            throw new IllegalArgumentException("Invalid number of rakias!");
        }
    }
}
