package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Model(
    String id,
    Set<Capability> capabilities,
    BigDecimal costPerKToken,
    int latencyMillis,
    int contextWindowTokens,
    double qualityScore,
    int capacity
) {
    public Model {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }

        if (capabilities == null || capabilities.isEmpty()) {
            throw new IllegalArgumentException("Capabilities must not be null or empty");
        }

        for (Capability capability : capabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Capabilities must not contain null");
            }
        }

        capabilities = Set.copyOf(capabilities);

        if (costPerKToken == null || costPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost per K token must not be null or negative");
        }

        if (latencyMillis < 0) {
            throw new IllegalArgumentException("Latency millis must not be negative");
        }

        if (contextWindowTokens <= 0) {
            throw new IllegalArgumentException("Context window tokens must be positive");
        }

        if (qualityScore < 0.0 || qualityScore > 1.0) {
            throw new IllegalArgumentException("Quality score must be in the range from 0 to 1");
        }

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Model model)) {
            return false;
        }

        return id.equals(model.id());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
