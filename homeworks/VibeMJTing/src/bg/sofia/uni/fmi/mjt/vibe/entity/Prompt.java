package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Prompt(
    String id,
    Set<Capability> requiredCapabilities,
    int estimatedTokens,
    BigDecimal maxCostPerKToken,
    int maxLatencyMillis
) {
    public Prompt {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }

        if (requiredCapabilities == null || requiredCapabilities.isEmpty()) {
            throw new IllegalArgumentException("Required capabilities must not be null or empty");
        }

        for (Capability capability : requiredCapabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Required capabilities must not contain null");
            }
        }

        requiredCapabilities = Set.copyOf(requiredCapabilities);

        if (estimatedTokens <= 0) {
            throw new IllegalArgumentException("Estimated tokens must be positive");
        }

        if (maxCostPerKToken == null || maxCostPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Max cost per K token must not be null or negative");
        }

        if (maxLatencyMillis < 0) {
            throw new IllegalArgumentException("Max latency millis must not be negative");
        }
    }
}

