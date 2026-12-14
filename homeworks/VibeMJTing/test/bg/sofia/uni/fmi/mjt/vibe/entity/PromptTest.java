package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PromptTest {

    @Test
    void testConstructorInitializesPromptCorrectly() {
        Prompt prompt = new Prompt("12345", Set.of(Capability.CODING, Capability.MULTILINGUAL),
            1000, new BigDecimal("2.0"), 500
        );

        assertEquals("12345", prompt.id(), "Prompt ID should match the value passed to constructor");
        assertEquals(Set.of(Capability.CODING, Capability.MULTILINGUAL), prompt.requiredCapabilities(),
            "Required capabilities should match the provided set"
        );
        assertEquals(1000, prompt.estimatedTokens(), "Estimated tokens should match the provided value");
        assertEquals(0, prompt.maxCostPerKToken().compareTo(new BigDecimal("2.0")),
            "Max cost should match the provided value"
        );
        assertEquals(500, prompt.maxLatencyMillis(), "Max latency should match the provided value");
    }

    @Test
    void testConstructorThrowsWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(null, Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500),
            "Constructor must reject null ID"
        );
    }

    @Test
    void testConstructorThrowsWhenIdIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("    ", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500),
            "Constructor must reject blank ID"
        );
    }

    @Test
    void testConstructorThrowsWhenRequiredCapabilitiesAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", null, 1000, new BigDecimal("2.0"), 500),
            "Constructor must reject null required capabilities"
        );
    }

    @Test
    void testConstructorThrowsWhenRequiredCapabilitiesAreEmpty() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", Set.of(), 1000, new BigDecimal("2.0"), 500),
            "Constructor must reject empty required capabilities"
        );
    }

    @Test
    void testConstructorThrowsWhenRequiredCapabilitiesContainNull() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);
        capabilities.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", capabilities, 1000, new BigDecimal("2.0"), 500),
            "Constructor must reject required capabilities containing null"
        );
    }

    @Test
    void testConstructorThrowsWhenEstimatedTokensAreNonPositive() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", Set.of(Capability.CODING), 0, new BigDecimal("2.0"), 500),
            "Constructor must reject non-positive estimated tokens"
        );
    }

    @Test
    void testConstructorThrowsWhenMaxCostPerKTokenIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", Set.of(Capability.CODING), 1000, null, 500),
            "Constructor must reject null max cost per k token"
        );
    }

    @Test
    void testConstructorThrowsWhenMaxCostPerKTokenIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", Set.of(Capability.CODING), 1000, new BigDecimal("-1.0"), 500),
            "Constructor must reject negative max cost per k token"
        );
    }

    @Test
    void testConstructorThrowsWhenMaxLatencyMillisIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("12345", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), -1),
            "Constructor must reject negative max latency millis"
        );
    }

    @Test
    void testConstructorMakesDefensiveCopyOfRequiredCapabilities() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        Prompt prompt = new Prompt("12345", capabilities, 1000, new BigDecimal("2.0"), 500);

        capabilities.add(Capability.AUDIO);

        assertEquals(Set.of(Capability.CODING), prompt.requiredCapabilities(),
            "Changes to the original set should not affect the prompt");
    }

    @Test
    void testRequiredCapabilitiesAreUnmodifiable() {
        Prompt prompt = new Prompt("12345", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        assertThrows(UnsupportedOperationException.class,
            () -> prompt.requiredCapabilities().add(Capability.AUDIO)
            , "Required capabilities should be unmodifiable");
    }
}
