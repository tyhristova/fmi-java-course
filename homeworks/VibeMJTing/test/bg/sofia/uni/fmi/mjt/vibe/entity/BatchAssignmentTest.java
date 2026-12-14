package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BatchAssignmentTest {
    @Test
    void testConstructorInitializesBatchAssignmentCorrectly() {
        BatchAssignment assignment = new BatchAssignment(
            Map.of("prompt1", "model1", "prompt2", "model2"),
            List.of("prompt3", "prompt4"), 1.5
        );

        assertEquals(Map.of("prompt1", "model1", "prompt2", "model2"), assignment.promptToModel(),
            "Prompt to model should match the map passed to constructor"
        );
        assertEquals(List.of("prompt3", "prompt4"), assignment.unassignedPromptIds(),
            "Unassigned prompt IDs should match the list passed to constructor"
        );
        assertEquals(1.5, assignment.totalScore(), "Total score should match the value passed to constructor");
    }

    @Test
    void testConstructorThrowsWhenPromptToModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(null, List.of("prompt2"), 0.8),
            "Constructor must reject null prompt to model"
        );
    }

    @Test
    void testConstructorThrowsWhenUnassignedPromptIdsAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(Map.of("prompt1", "model1"), null, 0.8),
            "Constructor must reject null unassigned prompt IDs"
        );
    }

    @Test
    void testConstructorThrowsWhenTotalScoreIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(Map.of("prompt1", "model1"), List.of("prompt2"), -0.5),
            "Constructor must reject negative total score"
        );
    }

    @Test
    void testConstructorMakesDefensiveCopyOfPromptToModel() {
        Map<String, String> promptToModel = new HashMap<>();
        promptToModel.put("prompt1", "model1");

        BatchAssignment assignment = new BatchAssignment(promptToModel, List.of("prompt2"), 0.8);

        promptToModel.put("prompt3", "model2");

        assertEquals(Map.of("prompt1", "model1"), assignment.promptToModel(),
            "Changes to the original map should not affect the batch assignment"
        );
    }

    @Test
    void testConstructorMakesDefensiveCopyOfUnassignedPromptIds() {
        List<String> unassignedPromptIds = new ArrayList<>();
        unassignedPromptIds.add("prompt2");

        BatchAssignment assignment = new BatchAssignment(Map.of("prompt1", "model1"), unassignedPromptIds, 0.8);

        unassignedPromptIds.add("prompt3");

        assertEquals(List.of("prompt2"), assignment.unassignedPromptIds(),
            "Changes to the original list should not affect the batch assignment"
        );
    }

    @Test
    void testConstructorAssignsUnmodifiablePromptToModelMap() {
        BatchAssignment assignment = new BatchAssignment(Map.of("prompt1", "model1"), List.of("prompt2"), 0.8);

        assertThrows(UnsupportedOperationException.class,
            () -> assignment.promptToModel().put("prompt3", "model2"),
            "Constructor must set an unmodifiable map to prompt to model"
        );
    }

    @Test
    void testConstructorAssignsUnmodifiableUnassignedPromptIdsList() {
        BatchAssignment assignment = new BatchAssignment(Map.of("prompt1", "model1"), List.of("prompt2"), 0.8);

        assertThrows(UnsupportedOperationException.class,
            () -> assignment.unassignedPromptIds().add("prompt3"),
            "Constructor must set an unmodifiable list to unassigned prompt IDs"
        );
    }

    @Test
    void testConstructorAcceptsEmptyPromptToModel() {
        BatchAssignment assignment = new BatchAssignment(Map.of(), List.of("prompt1", "prompt2"), 0.0);

        assertEquals(Map.of(), assignment.promptToModel(), "Constructor should accept empty prompt to model map");
    }

    @Test
    void testConstructorAcceptsEmptyUnassignedPromptIds() {
        BatchAssignment assignment = new BatchAssignment(Map.of("prompt1", "model1"), List.of(), 0.8);

        assertEquals(List.of(), assignment.unassignedPromptIds(),
            "Constructor should accept empty unassigned prompt IDs list"
        );
    }

    @Test
    void testConstructorAcceptsZeroTotalScore() {
        BatchAssignment assignment = new BatchAssignment(Map.of(), List.of("prompt1"), 0.0);

        assertEquals(0.0, assignment.totalScore(), "Constructor should accept zero total score");
    }
}
