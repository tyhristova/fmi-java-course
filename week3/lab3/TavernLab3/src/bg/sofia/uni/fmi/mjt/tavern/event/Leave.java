package bg.sofia.uni.fmi.mjt.tavern.event;

public record Leave(String guest) implements Event {
    public Leave {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Invalid guest!");
        }
    }
}
