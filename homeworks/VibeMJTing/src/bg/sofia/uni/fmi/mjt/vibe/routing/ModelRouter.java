package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelRouter {
    private final EligibilityChecker eligibilityChecker = new EligibilityChecker();

    public RoutingResult route(Collection<Model> models, Prompt prompt, ScoringStrategy strategy) {
        if (models == null || prompt == null || strategy == null) {
            throw new IllegalArgumentException("Arguments must not be null or empty");
        }

        List<ScoredCandidate> candidates = createScoredCandidates(models, prompt, strategy);

        if (candidates.isEmpty()) {
            throw new NoEligibleModelException("No eligible scored candidates");
        }

        candidates.sort(new ScoredCandidateComparator());

        ScoredCandidate bestCandidate = candidates.removeFirst();

        Model chosenModel = bestCandidate.model();
        double score = bestCandidate.score();

        List<Model> alternatives = new ArrayList<>();

        for (ScoredCandidate scoredCandidate : candidates) {
            alternatives.add(scoredCandidate.model());
        }

        return new RoutingResult(prompt, chosenModel, score, alternatives);
    }

    private List<ScoredCandidate> createScoredCandidates(
        Collection<Model> models, Prompt prompt, ScoringStrategy strategy
    ) {
        List<ScoredCandidate> candidates = new ArrayList<>();

        for (Model model : models) {
            if (eligibilityChecker.isEligible(model, prompt)) {
                double score = strategy.score(model, prompt);
                candidates.add(new ScoredCandidate(prompt, model, score));
            }
        }

        return candidates;
    }

    public BatchAssignment routeBatch(Collection<Model> models, List<Prompt> prompts, ScoringStrategy strategy) {
        validateBatchArguments(models, prompts, strategy);
        List<ScoredCandidate> candidates = createBatchCandidates(models, prompts, strategy);
        candidates.sort(new ScoredCandidateComparator());
        Map<String, Integer> remainingCapacity = initializeRemainingCapacity(models);
        Map<String, String> promptToModel = new HashMap<>();
        double totalScore = 0.0;

        for (ScoredCandidate candidate : candidates) {
            String promptId = candidate.prompt().id();
            String modelId = candidate.model().id();

            if (promptToModel.containsKey(promptId)) {
                continue;
            }

            int capacity = remainingCapacity.get(modelId);
            if (capacity == 0) {
                continue;
            }

            promptToModel.put(promptId, modelId);
            remainingCapacity.put(modelId, capacity - 1);
            totalScore += candidate.score();
        }
        List<String> unassignedPromptIds = findUnassignedPromptIds(prompts, promptToModel);

        return new BatchAssignment(promptToModel, unassignedPromptIds, totalScore);
    }

    private void validateBatchArguments(Collection<Model> models, List<Prompt> prompts, ScoringStrategy strategy) {
        if (models == null || prompts == null || strategy == null) {
            throw new IllegalArgumentException("Arguments must not be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts contain null");
            }
        }
    }

    private List<ScoredCandidate> createBatchCandidates(
        Collection<Model> models, List<Prompt> prompts, ScoringStrategy strategy
    ) {
        List<ScoredCandidate> candidates = new ArrayList<>();

        for (Prompt prompt : prompts) {
            candidates.addAll(createScoredCandidates(models, prompt, strategy));
        }

        return candidates;
    }

    private Map<String, Integer> initializeRemainingCapacity(Collection<Model> models) {
        Map<String, Integer> remainingCapacity = new HashMap<>();

        for (Model model : models) {
            remainingCapacity.put(model.id(), model.capacity());
        }

        return remainingCapacity;
    }

    private List<String> findUnassignedPromptIds(List<Prompt> prompts, Map<String, String> promptToModel) {
        List<String> unassignedPromptIds = new ArrayList<>();

        for (Prompt prompt : prompts) {
            if (!promptToModel.containsKey(prompt.id())) {
                unassignedPromptIds.add(prompt.id());
            }
        }

        return unassignedPromptIds;
    }
}
