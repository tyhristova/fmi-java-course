package bg.sofia.uni.fmi.mjt.tavern.event;

public record Cheat(String cheater, String victim) implements Event {
    public Cheat {
        if (cheater == null || cheater.isBlank()
            || victim == null || victim.isBlank()
            || cheater.equals(victim)) {
            throw new IllegalArgumentException("Invalid arguments!");
        }
    }
}
