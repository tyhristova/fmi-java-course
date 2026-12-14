package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FastestScoringStrategyTest {
    private static final double DELTA = 0.000001;

    private ScoringStrategy strategy;
    private Prompt prompt;

    @BeforeEach
    void setUp() {
        strategy = new FastestScoringStrategy();

        prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("5.0"), 5000);
    }

    private Model createModel(int latencyMillis) {
        return new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal("1.0"), latencyMillis, 2000, 0.8, 10
        );
    }

    @Test
    void testScoreThrowsWhenModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(null, prompt),
            "Score must reject null model"
        );
    }

    @Test
    void testScoreThrowsWhenPromptIsNull() {
        Model model = createModel(1000);

        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(model, null),
            "Score must reject null prompt"
        );
    }

    @Test
    void testScoreCalculatesCorrectly() {
        Model model = createModel(1000);

        assertEquals(0.5, strategy.score(model, prompt), DELTA,
            "Score should be calculated according to the latency formula"
        );
    }

    @Test
    void testScoreReturnsOneWhenLatencyIsZero() {
        Model model = createModel(0);

        assertEquals(1.0, strategy.score(model, prompt), DELTA,
            "Model with zero latency should receive the maximum score"
        );
    }

    @Test
    void testScoreCalculatesCorrectlyWhenLatencyIsBelowOneSecond() {
        Model model = createModel(500);

        assertEquals(0.6666666667, strategy.score(model, prompt), DELTA,
            "Score should account for fractional seconds");
    }

    @Test
    void testScoreIsHigherForFasterModel() {
        Model fasterModel = createModel(500);
        Model slowerModel = createModel(2000);

        assertTrue(strategy.score(fasterModel, prompt) > strategy.score(slowerModel, prompt),
            "Faster model should receive a higher score"
        );
    }
}
