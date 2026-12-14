package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScoredCandidateComparatorTest {
    private ScoredCandidateComparator comparator;

    @BeforeEach
    void setUp() {
        comparator = new ScoredCandidateComparator();
    }

    private Model createModel(String id) {
        return new Model(
            id, Set.of(Capability.CODING), new BigDecimal("1.0"), 200, 2000, 0.8, 10
        );
    }

    private Prompt createPrompt(String id) {
        return new Prompt(
            id, Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500
        );
    }

    @Test
    void testCompareOrdersCandidatesByScoreDescending() {
        ScoredCandidate first = new ScoredCandidate(createPrompt("prompt2"), createModel("model2"), 0.9);
        ScoredCandidate second = new ScoredCandidate(createPrompt("prompt1"), createModel("model1"), 0.5);

        assertTrue(comparator.compare(first, second) < 0, "Candidate with higher score must come first");
        assertTrue(comparator.compare(second, first) > 0, "Candidate with lower score must come last");
    }

    @Test
    void testCompareOrdersCandidatesByPromptIdWhenScoresAreEqual() {
        ScoredCandidate first = new ScoredCandidate(createPrompt("prompt1"), createModel("model2"), 0.8);
        ScoredCandidate second = new ScoredCandidate(createPrompt("prompt2"), createModel("model1"), 0.8);

        assertTrue(comparator.compare(first, second) < 0, "Candidates with equal scores must be ordered by prompt ID");
        assertTrue(comparator.compare(second, first) > 0, "Prompt IDs must be compared in ascending order");
    }

    @Test
    void testCompareOrdersCandidatesByModelIdWhenScoresAndPromptIdsAreEqual() {
        Prompt prompt = createPrompt("prompt1");

        ScoredCandidate first = new ScoredCandidate(prompt, createModel("model1"), 0.8);
        ScoredCandidate second = new ScoredCandidate(prompt, createModel("model2"), 0.8);

        assertTrue(comparator.compare(first, second) < 0,
            "Candidates with equal scores and prompt IDs must be ordered by model ID"
        );
        assertTrue(comparator.compare(second, first) > 0,
            "Model IDs must be compared in ascending order"
        );
    }

    @Test
    void testCompareReturnsZeroWhenAllCriteriaAreEqual() {
        ScoredCandidate first = new ScoredCandidate(createPrompt("prompt1"), createModel("model1"), 0.8);
        ScoredCandidate second = new ScoredCandidate(createPrompt("prompt1"), createModel("model1"), 0.8);

        assertEquals(0, comparator.compare(first, second),
            "Candidates with equal scores, prompt IDs and model IDs must compare to zero"
        );
    }
}
