package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModelTest {

    @Test
    void testConstructorInitializesModelCorrectly() {
        Model model = new Model(
            "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
            1, 1, 0.5, 20
        );

        assertEquals("12345", model.id(), "Model ID should match the value passed to constructor");
        assertEquals(Set.of(Capability.CODING, Capability.MULTILINGUAL), model.capabilities(),
            "Capabilities should match the set passed to constructor"
        );
        assertEquals(0, model.costPerKToken().compareTo(new BigDecimal("1.0")),
            "Cost per K token should match the value passed to constructor"
        );
        assertEquals(1, model.latencyMillis(), "Latency should match the value passed to constructor");
        assertEquals(1, model.contextWindowTokens(), "Context window tokens should match the value passed to constructor");
        assertEquals(0.5, model.qualityScore(), "Quality score should match the value passed to constructor");
        assertEquals(20, model.capacity(), "Capacity should match the value passed to constructor");
    }

    @Test
    void testConstructorThrowsWhenIdIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "     ", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                1, 1, 0.5, 20),
            "Constructor should reject blank ID"
        );
    }

    @Test
    void testConstructorThrowsWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                null, Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                1, 1, 0.5, 20),
            "Constructor should reject null ID"
        );
    }

    @Test
    void testConstructorThrowsWhenCapabilitiesAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", null, new BigDecimal("1.0"),
                1, 1, 0.5, 20),
            "Constructor should reject null capabilities"
        );
    }

    @Test
    void testConstructorThrowsWhenCapabilitiesAreEmpty() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(), new BigDecimal("1.0"),
                1, 1, 0.5, 20),
            "Constructor should reject empty capabilities"
        );
    }

    @Test
    void testConstructorThrowsWhenCostPerKTokensAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), null,
                1, 1, 0.5, 20),
            "Constructor should reject null cost per k tokens"
        );
    }

    @Test
    void testConstructorThrowsWhenCostPerKTokensAreNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("-1.0"),
                1, 1, 0.5, 20),
            "Constructor should reject negative cost per k tokens"
        );
    }

    @Test
    void testConstructorThrowsWhenLatencyMillisAreNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                -1, 1, 0.5, 20),
            "Constructor should reject negative latency millis"
        );
    }

    @Test
    void testConstructorThrowsWhenContextWindowTokensAreNonPositive() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                1, 0, 0.5, 20),
            "Constructor should reject non-positive context window tokens"
        );
    }

    @Test
    void testConstructorThrowsWhenQualityScoreIsOutOfRangeFrom0To1() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                1, 1, 1.5, 20),
            "Constructor should reject quality score out of the range from 0 to 1"
        );
    }

    @Test
    void testConstructorThrowsWhenCapacityIsBelow1() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(
                "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
                1, 1, 0.5, 0),
            "Constructor should reject capacity below 1"
        );
    }

    @Test
    void testConstructorAssignsUnmodifiableCapabilitiesSet() {
        Model model = new Model(
            "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
            1, 1, 0.5, 20
        );

        assertThrows(UnsupportedOperationException.class,
            () -> model.capabilities().add(Capability.AUDIO),
            "Constructor must set an unmodifiable set to capabilities"
        );
    }

    @Test
    void testConstructorMakesDefensiveCopyOfCapabilities() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        Model model = new Model(
            "12345", capabilities, new BigDecimal("1.0"),
            1, 1, 0.5, 20
        );

        capabilities.add(Capability.AUDIO);

        assertEquals(Set.of(Capability.CODING), model.capabilities(),
            "Changes to the original set should not affect the model"
        );
    }

    @Test
    void testModelEqualityWithDifferentParametersButSameIDs() {
        Model model1 = new Model(
            "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
            1, 1, 0.5, 20
        );

        Model model2 = new Model(
            "12345", Set.of(Capability.AUDIO), new BigDecimal("10.0"),
            3, 5, 0.2, 10
        );

        assertEquals(model1, model2, "Models with same IDs must be equals");
        assertEquals(model1.hashCode(), model2.hashCode(), "Equal models should have the same hash code");
    }
}
