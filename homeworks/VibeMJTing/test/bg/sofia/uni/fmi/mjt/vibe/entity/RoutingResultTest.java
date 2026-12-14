package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RoutingResultTest {
    @Test
    void testConstructorInitializesRoutingResultCorrectly() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        Model alternative = new Model(
            "model2", Set.of(Capability.CODING), new BigDecimal("1.5"), 200, 3000, 0.7, 5
        );

        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.8, List.of(alternative));

        assertEquals(prompt, result.prompt(), "Prompt should match the value passed to constructor");
        assertEquals(chosenModel, result.chosenModel(), "Chosen model should match the value passed to constructor");
        assertEquals(0.8, result.score(), "Score should match the value passed to constructor");
        assertEquals(List.of(alternative), result.alternatives(),
            "Alternatives should match the list passed to constructor"
        );
    }

    @Test
    void testConstructorThrowsWhenPromptIsNull() {
        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(null, chosenModel, 0.8, List.of()),
            "Constructor must reject null prompt"
        );
    }

    @Test
    void testConstructorThrowsWhenChosenModelIsNull() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, null, 0.8, List.of()),
            "Constructor must reject null chosen model"
        );
    }

    @Test
    void testConstructorThrowsWhenScoreIsNegative() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, chosenModel, -0.1, List.of()),
            "Constructor must reject negative score"
        );
    }

    @Test
    void testConstructorThrowsWhenAlternativesAreNull() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, chosenModel, 0.8, null),
            "Constructor must reject null alternatives"
        );
    }

    @Test
    void testConstructorThrowsWhenAlternativesContainNull() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        List<Model> alternatives = new ArrayList<>();
        alternatives.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, chosenModel, 0.8, alternatives),
            "Constructor must reject alternatives containing null"
        );
    }

    @Test
    void testConstructorMakesDefensiveCopyOfAlternatives() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        Model alternative = new Model(
            "model2", Set.of(Capability.CODING), new BigDecimal("1.5"), 200, 3000, 0.7, 5
        );

        List<Model> alternatives = new ArrayList<>();
        alternatives.add(alternative);

        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.8, alternatives);

        alternatives.clear();

        assertEquals(List.of(alternative), result.alternatives(),
            "Changes to the original list should not affect the routing result"
        );
    }

    @Test
    void testConstructorAssignsUnmodifiableAlternativesList() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        Model alternative = new Model(
            "model2", Set.of(Capability.CODING), new BigDecimal("1.5"), 200, 3000, 0.7, 5
        );

        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.8, List.of(alternative));

        assertThrows(UnsupportedOperationException.class,
            () -> result.alternatives().clear(),
            "Constructor must set an unmodifiable list to alternatives"
        );
    }

    @Test
    void testConstructorAcceptsEmptyAlternatives() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.8, List.of());

        assertEquals(List.of(), result.alternatives(), "Constructor should accept empty alternatives");
    }

    @Test
    void testConstructorAcceptsZeroScore() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);

        Model chosenModel = new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), 100, 2000, 0.8, 10
        );

        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.0, List.of());

        assertEquals(0.0, result.score(), "Constructor should accept zero score");
    }
}
