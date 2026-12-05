package bg.sofia.uni.fmi.mjt.tavern.event;

public record Insult(String from, String to) implements Event {
    public Insult {
        if (from == null || from.isBlank()
            || to == null || to.isBlank()
            || from.equals(to)) {
            throw new IllegalArgumentException("Invalid arguments!");
        }
    }
}
