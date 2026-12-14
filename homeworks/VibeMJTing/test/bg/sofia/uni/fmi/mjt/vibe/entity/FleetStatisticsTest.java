package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsTest {
    @Test
    void testConstructorInitializesFleetStatisticsCorrectly() {
        FleetStatistics statistics = new FleetStatistics(
            5, Capability.CODING, Capability.MULTILINGUAL, "model1", 2500.5
        );

        assertEquals(5, statistics.totalModels(),
            "Total models should match the value passed to constructor");
        assertEquals(Capability.CODING, statistics.mostCommonCapability(),
            "Most common capability should match the value passed to constructor");
        assertEquals(Capability.MULTILINGUAL, statistics.mostDemandedCapability(),
            "Most demanded capability should match the value passed to constructor");
        assertEquals("model1", statistics.cheapestModelId(),
            "Cheapest model ID should match the value passed to constructor");
        assertEquals(2500.5, statistics.averageContextWindow(),
            "Average context window should match the value passed to constructor");
    }

    @Test
    void testConstructorThrowsWhenTotalModelsIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(-1, Capability.CODING, Capability.MULTILINGUAL, "model1", 2500.5),
            "Constructor must reject negative total models"
        );
    }

    @Test
    void testConstructorThrowsWhenCheapestModelIdIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(5, Capability.CODING, Capability.MULTILINGUAL, "    ", 2500.5),
            "Constructor must reject blank cheapest model ID"
        );
    }

    @Test
    void testConstructorThrowsWhenAverageContextWindowIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new FleetStatistics(5, Capability.CODING, Capability.MULTILINGUAL, "model1", -1.0),
            "Constructor must reject negative average context window"
        );
    }

    @Test
    void testConstructorAcceptsNullMostCommonCapability() {
        FleetStatistics statistics = new FleetStatistics(0, null, Capability.CODING, null, 0.0);

        assertNull(statistics.mostCommonCapability(), "Constructor should accept null most common capability");
    }

    @Test
    void testConstructorAcceptsNullMostDemandedCapability() {
        FleetStatistics statistics = new FleetStatistics(5, Capability.CODING, null, "model1", 2500.5);

        assertNull(statistics.mostDemandedCapability(), "Constructor should accept null most demanded capability");
    }

    @Test
    void testConstructorAcceptsNullCheapestModelId() {
        FleetStatistics statistics = new FleetStatistics(0, null, Capability.CODING, null, 0.0);

        assertNull(statistics.cheapestModelId(), "Constructor should accept null cheapest model ID");
    }

    @Test
    void testConstructorAcceptsZeroTotalModels() {
        FleetStatistics statistics = new FleetStatistics(0, null, null, null, 0.0);

        assertEquals(0, statistics.totalModels(), "Constructor should accept zero total models");
    }

    @Test
    void testConstructorAcceptsZeroAverageContextWindow() {
        FleetStatistics statistics = new FleetStatistics(0, null, null, null, 0.0);

        assertEquals(0.0, statistics.averageContextWindow(), "Constructor should accept zero average context window");
    }
}
