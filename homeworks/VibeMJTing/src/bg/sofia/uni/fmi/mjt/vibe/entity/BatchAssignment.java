package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;
import java.util.Map;

public record BatchAssignment(Map<String, String> promptToModel, List<String> unassignedPromptIds, double totalScore) {
    public BatchAssignment {
        if (promptToModel == null) {
            throw new IllegalArgumentException("Prompt to model must not be null");
        }

        promptToModel = Map.copyOf(promptToModel);

        if (unassignedPromptIds == null) {
            throw new IllegalArgumentException("Unassigned prompt IDs must not be null");
        }

        unassignedPromptIds = List.copyOf(unassignedPromptIds);

        if (totalScore < 0) {
            throw new IllegalArgumentException("Total score must not be negative");
        }
    }
}
