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

public class BalancedScoringStrategyTest {
    private static final double DELTA = 0.000001;

    private ScoringStrategy strategy;
    private Prompt prompt;

    @BeforeEach
    void setUp() {
        strategy = new BalancedScoringStrategy();

        prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("5.0"), 5000);
    }

    private Model createModel(String cost, int latency, int contextWindow, double quality) {
        return new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal(cost), latency, contextWindow, quality, 10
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
        Model model = createModel("1.0", 1000, 2000, 0.8);

        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(model, null),
            "Score must reject null prompt"
        );
    }

    @Test
    void testScoreCalculatesCorrectly() {
        Model model = createModel("1.0", 1000, 2000, 0.8);

        assertEquals(0.69, strategy.score(model, prompt), DELTA,
            "Score should be calculated according to the balanced formula"
        );
    }

    @Test
    void testScoreReturnsOneForPerfectModel() {
        Model model = createModel("0.0", 0, 2000, 1.0);

        assertEquals(1.0, strategy.score(model, prompt), DELTA,
            "Perfect model should receive the maximum score"
        );
    }

    @Test
    void testScoreCalculatesCorrectlyWithFractionalHeadroom() {
        Model model = createModel("1.0", 1000, 1500, 0.8);

        assertEquals(0.64, strategy.score(model, prompt), DELTA,
            "Score should account for fractional headroom"
        );
    }

    @Test
    void testScoreCapsHeadroomAtOne() {
        Model model = createModel("1.0", 1000, 10000, 0.8);

        assertEquals(0.69, strategy.score(model, prompt), DELTA,
            "Headroom score must not exceed one"
        );
    }

    @Test
    void testScoreCalculatesCorrectlyWhenContextWindowMatchesEstimatedTokens() {
        Model model = createModel("1.0", 1000, 1000, 0.8);

        assertEquals(0.59, strategy.score(model, prompt), DELTA,
            "Score should be correct when context window matches estimated tokens"
        );
    }

    @Test
    void testScoreCalculatesCorrectlyWhenQualityScoreIsZero() {
        Model model = createModel("1.0", 1000, 2000, 0.0);

        assertEquals(0.45, strategy.score(model, prompt), DELTA,
            "Score should be calculated correctly with zero quality score"
        );
    }

    @Test
    void testScoreIsHigherForModelWithHigherQuality() {
        Model higherQualityModel = createModel("1.0", 1000, 2000, 1.0);
        Model lowerQualityModel = createModel("1.0", 1000, 2000, 0.5);

        assertTrue(strategy.score(higherQualityModel, prompt) > strategy.score(lowerQualityModel, prompt),
            "Model with higher quality should receive a higher score"
        );
    }

    @Test
    void testScoreDoesNotOverflowWithLargeEstimatedTokens() {
        Model model = createModel("1.0", 1000, Integer.MAX_VALUE, 0.8);

        Prompt largePrompt = new Prompt(
            "prompt2", Set.of(Capability.CODING), Integer.MAX_VALUE, new BigDecimal("5.0"), 5000
        );

        assertEquals(0.59, strategy.score(model, largePrompt), DELTA,
            "Score should be calculated without integer overflow"
        );
    }
}
