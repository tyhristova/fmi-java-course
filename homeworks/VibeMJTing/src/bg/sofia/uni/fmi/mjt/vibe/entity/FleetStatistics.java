package bg.sofia.uni.fmi.mjt.vibe.entity;

public record FleetStatistics(
    int totalModels,
    Capability mostCommonCapability,
    Capability mostDemandedCapability,
    String cheapestModelId,
    double averageContextWindow
) {
    public FleetStatistics {
        if (totalModels < 0) {
            throw new IllegalArgumentException("Total models must not be negative");
        }

        if (cheapestModelId != null && cheapestModelId.isBlank()) {
            throw new IllegalArgumentException("Cheapest model ID must not be blank");
        }

        if (averageContextWindow < 0) {
            throw new IllegalArgumentException("Average context window must not be negative");
        }
    }
}
