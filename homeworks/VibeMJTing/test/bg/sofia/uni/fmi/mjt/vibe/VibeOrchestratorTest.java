package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.FastestScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VibeOrchestratorTest {

    private static final double DELTA = 0.000001;

    private VibeOrchestratorAPI orchestrator;
    private Prompt prompt;
    private ScoringStrategy strategy;

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();

        prompt = new Prompt(
            "prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500
        );

        strategy = new CheapestScoringStrategy();
    }

    private Model createModel(String id, Set<Capability> capabilities) {
        return createModel(id, capabilities, "1.0", 200, 2000, 0.8, 10);
    }

    private Model createModel(String id, Set<Capability> capabilities, String cost, int latency,
                              int contextWindow, double quality, int capacity) {
        return new Model(id, capabilities, new BigDecimal(cost), latency, contextWindow, quality, capacity);
    }

    private Prompt createPrompt(String id) {
        return new Prompt(id, Set.of(Capability.CODING), 1000, new BigDecimal("2.0"), 500);
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, 1000, new BigDecimal("2.0"), 500);
    }

    @Test
    void testFindEligibleModelsThrowsWhenPromptIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.findEligibleModels(null),
            "FindEligibleModels must not accept null prompt"
        );
    }

    @Test
    void testFindEligibleModelsReturnsEmptyListWhenRegistryIsEmpty() {
        assertEquals(List.of(), orchestrator.findEligibleModels(prompt),
            "FindEligibleModels must return an empty list when registry is empty"
        );
    }

    @Test
    void testFindEligibleModelsReturnsEmptyListWhenNoModelsAreEligible() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.AUDIO)));

        assertEquals(List.of(), orchestrator.findEligibleModels(prompt),
            "FindEligibleModels must return an empty list when no models are eligible"
        );
    }

    @Test
    void testFindEligibleModelsReturnsOnlyEligibleModels() {
        Model eligibleModel = createModel("model1", Set.of(Capability.CODING));
        Model ineligibleModel = createModel("model2", Set.of(Capability.AUDIO));

        orchestrator.registerModel(eligibleModel);
        orchestrator.registerModel(ineligibleModel);

        assertEquals(List.of(eligibleModel), orchestrator.findEligibleModels(prompt),
            "FindEligibleModels must return only eligible models"
        );
    }

    @Test
    void testFindEligibleModelsReturnsModelsSortedById() {
        Model model1 = createModel("alpha", Set.of(Capability.CODING));
        Model model2 = createModel("beta", Set.of(Capability.CODING));
        Model model3 = createModel("gamma", Set.of(Capability.CODING));

        orchestrator.registerModel(model3);
        orchestrator.registerModel(model1);
        orchestrator.registerModel(model2);

        assertEquals(List.of(model1, model2, model3),
            orchestrator.findEligibleModels(prompt),
            "FindEligibleModels must return models sorted by ID"
        );
    }

    @Test
    void testFindEligibleModelsReturnsUnmodifiableList() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        List<Model> eligibleModels = orchestrator.findEligibleModels(prompt);

        assertThrows(UnsupportedOperationException.class,
            () -> eligibleModels.clear(),
            "FindEligibleModels must return an unmodifiable list"
        );
    }

    @Test
    void testRouteThrowsWhenPromptIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.route(null, strategy),
            "Route must not accept null prompt"
        );
    }

    @Test
    void testRouteThrowsWhenStrategyIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.route(prompt, null),
            "Route must not accept null strategy"
        );
    }

    @Test
    void testRouteThrowsWhenRegistryIsEmpty() {
        assertThrows(NoEligibleModelException.class,
            () -> orchestrator.route(prompt, strategy),
            "Route must throw when registry is empty"
        );
    }

    @Test
    void testRouteThrowsWhenNoModelsAreEligible() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.AUDIO)));

        assertThrows(NoEligibleModelException.class,
            () -> orchestrator.route(prompt, strategy),
            "Route must throw when no models are eligible"
        );
    }

    @Test
    void testRouteReturnsCorrectResultWhenOnlyOneModelIsEligible() {
        Model model = createModel("model1", Set.of(Capability.CODING));

        orchestrator.registerModel(model);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(prompt, result.prompt(), "Routing result must contain the provided prompt");
        assertEquals(model, result.chosenModel(), "Route must choose the only eligible model");
        assertEquals(0.5, result.score(), DELTA, "Routing result must contain the correct score");
        assertTrue(result.alternatives().isEmpty(), "Alternatives must be empty when only one model is eligible");
    }

    @Test
    void testRouteChoosesModelWithHighestScore() {
        Model expensiveModel = createModel(
            "model1", Set.of(Capability.CODING), "2.0", 200, 2000, 0.8, 10
        );

        Model cheaperModel = createModel(
            "model2", Set.of(Capability.CODING), "0.5", 200, 2000, 0.8, 10
        );

        orchestrator.registerModel(expensiveModel);
        orchestrator.registerModel(cheaperModel);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(cheaperModel, result.chosenModel(), "Route must choose the model with the highest score");
        assertEquals(0.6666666667, result.score(), DELTA,
            "Routing result must contain the score of the chosen model"
        );
        assertEquals(List.of(expensiveModel), result.alternatives(),
            "Alternatives must contain the remaining eligible model"
        );
    }

    @Test
    void testRouteBreaksTiesByModelId() {
        Model model1 = createModel("alpha", Set.of(Capability.CODING));
        Model model2 = createModel("beta", Set.of(Capability.CODING));

        orchestrator.registerModel(model2);
        orchestrator.registerModel(model1);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(model1, result.chosenModel(), "Route must choose the model with smaller ID when scores are equal");
        assertEquals(List.of(model2), result.alternatives(), "Alternatives must contain the remaining model");
    }

    @Test
    void testRouteReturnsAlternativesInCorrectOrder() {
        Model model1 = createModel(
            "alpha", Set.of(Capability.CODING), "2.0", 200, 2000, 0.8, 10
        );

        Model model2 = createModel(
            "beta", Set.of(Capability.CODING), "1.0", 200, 2000, 0.8, 10
        );

        Model model3 = createModel(
            "gamma", Set.of(Capability.CODING), "0.5", 200, 2000, 0.8, 10
        );

        Model model4 = createModel(
            "delta", Set.of(Capability.CODING), "1.0", 200, 2000, 0.8, 10
        );

        orchestrator.registerModel(model4);
        orchestrator.registerModel(model1);
        orchestrator.registerModel(model3);
        orchestrator.registerModel(model2);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(model3, result.chosenModel(), "Route must choose the model with the highest score");
        assertEquals(List.of(model2, model4, model1), result.alternatives(),
            "Alternatives must be sorted by score and then by model ID");
    }

    @Test
    void testRouteUsesProvidedScoringStrategy() {
        Model cheaperModel = createModel(
            "model1", Set.of(Capability.CODING), "0.5", 400, 2000, 0.8, 10
        );

        Model fasterModel = createModel(
            "model2", Set.of(Capability.CODING), "2.0", 100, 2000, 0.8, 10
        );

        orchestrator.registerModel(cheaperModel);
        orchestrator.registerModel(fasterModel);

        RoutingResult cheapestResult = orchestrator.route(prompt, new CheapestScoringStrategy());
        RoutingResult fastestResult = orchestrator.route(prompt, new FastestScoringStrategy());

        assertEquals(cheaperModel, cheapestResult.chosenModel(), "Cheapest strategy must choose the cheaper model");

        assertEquals(fasterModel, fastestResult.chosenModel(), "Fastest strategy must choose the faster model");
    }

//    public BatchAssignment routeBatch(Collection<Model> models, List<Prompt> prompts, ScoringStrategy strategy) {
//        validateBatchArguments(models, prompts, strategy);
//
//        List<ScoredCandidate> candidates = createBatchCandidates(models, prompts, strategy);
//        candidates.sort(new ScoredCandidateComparator());
//
//        Map<String, Integer> remainingCapacity = initializeRemainingCapacity(models);
//        Map<String, String> promptToModel = new HashMap<>();
//        double totalScore = 0.0;
//
//        for (ScoredCandidate candidate : candidates) {
//            String promptId = candidate.prompt().id();
//            String modelId = candidate.model().id();
//
//            if (promptToModel.containsKey(promptId)) {
//                continue;
//            }
//
//            int capacity = remainingCapacity.get(modelId);
//
//            if (capacity == 0) {
//                continue;
//            }
//
//            promptToModel.put(promptId, modelId);
//            remainingCapacity.put(modelId, capacity - 1);
//            totalScore += candidate.score();
//        }
//
//        List<String> unassignedPromptIds = findUnassignedPromptIds(prompts, promptToModel);
//
//        return new BatchAssignment(promptToModel, unassignedPromptIds, totalScore);
//    }

//    @Override
//    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
//        return modelRouter.routeBatch(registry.getModels(), prompts, strategy);
//    }

    @Test
    void testRouteBatchThrowsWhenPromptsAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(null, strategy),
            "RouteBatch must not accept null prompts"
        );
    }

    @Test
    void testRouteBatchThrowsWhenStrategyIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(List.of(prompt), null),
            "RouteBatch must not accept null startegy"
        );
    }

    @Test
    void testRouteBatchThrowsWhenPromptsContainNull() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(prompt);
        prompts.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(prompts, strategy),
            "RouteBatch must not accept prompts containing null"
        );
    }

    @Test
    void testRouteBatchReturnsAllPromptsUnassignedWhenRegistryIsEmpty() {
        BatchAssignment result = orchestrator.routeBatch(List.of(prompt), strategy);

        assertTrue(result.promptToModel().isEmpty(), "Assignments must be empty when registry is empty");
        assertEquals(List.of(prompt.id()), result.unassignedPromptIds(),
            "All prompts must remain unassigned when registry is empty"
        );
        assertEquals(0.0, result.totalScore(), DELTA, "Total score must be zero when registry is empty");
    }

    @Test
    void testRouteBatchReturnsEmptyAssignmentWhenPromptsAreEmpty() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        BatchAssignment result = orchestrator.routeBatch(List.of(), strategy);

        assertTrue(result.promptToModel().isEmpty(), "Assignments must be empty when no prompts are provided");
        assertTrue(result.unassignedPromptIds().isEmpty(),
            "Unassigned prompt IDs must be empty when no prompts are provided"
        );
        assertEquals(0.0, result.totalScore(), DELTA,
            "Total score must be zero when no prompts are provided"
        );
    }

    @Test
    void testRouteBatchInitializesRemainingCapacityCorrectly() {
        Model model = createModel(
            "model1", Set.of(Capability.CODING), "1.0", 200, 2000, 0.8, 2
        );

        orchestrator.registerModel(model);

        Prompt prompt2 = createPrompt("prompt2");
        Prompt prompt3 = createPrompt("prompt3");

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt, prompt2, prompt3), strategy);

        assertEquals(Map.of("prompt1", "model1", "prompt2", "model1"), result.promptToModel(),
            "RouteBatch must assign prompts according to model capacity"
        );
        assertEquals(List.of("prompt3"), result.unassignedPromptIds(),
            "Prompts exceeding model capacity must remain unassigned"
        );
        assertEquals(1.0, result.totalScore(), DELTA,
            "Total score must be the sum of assigned prompt scores"
        );
    }

    @Test
    void testRouteBatchAssignsToAlternativeModelWhenCapacityIsReached() {
        Model cheaperModel = createModel(
            "model1", Set.of(Capability.CODING), "0.0", 200, 2000, 0.8, 1
        );

        Model expensiveModel = createModel(
            "model2", Set.of(Capability.CODING), "1.0", 200, 2000, 0.8, 1
        );

        orchestrator.registerModel(cheaperModel);
        orchestrator.registerModel(expensiveModel);

        Prompt prompt2 = createPrompt("prompt2");

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt, prompt2), strategy);

        assertEquals(Map.of("prompt1", "model1", "prompt2", "model2"), result.promptToModel(),
            "RouteBatch must use alternative models when capacity is reached"
        );
        assertTrue(result.unassignedPromptIds().isEmpty(),
            "All prompts must be assigned when enough capacity is available"
        );
        assertEquals(1.5, result.totalScore(), DELTA,
            "Total score must include both assignments"
        );
    }

    @Test
    void testRouteBatchAssignsEachPromptOnlyOnce() {
        Model model1 = createModel("model1", Set.of(Capability.CODING));
        Model model2 = createModel("model2", Set.of(Capability.CODING));

        orchestrator.registerModel(model1);
        orchestrator.registerModel(model2);

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt), strategy);

        assertEquals(Map.of("prompt1", "model1"), result.promptToModel(),
            "Each prompt must be assigned to only one model"
        );
        assertEquals(0.5, result.totalScore(), DELTA,
            "Score of a prompt must not be counted more than once"
        );
    }

    @Test
    void testRouteBatchIgnoresIneligibleModels() {
        Model model = createModel("model1", Set.of(Capability.AUDIO));

        orchestrator.registerModel(model);

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt), strategy);

        assertTrue(result.promptToModel().isEmpty(), "RouteBatch must not assign prompts to ineligible models");
        assertEquals(List.of(prompt.id()), result.unassignedPromptIds(),
            "Prompts without eligible models must remain unassigned"
        );
        assertEquals(0.0, result.totalScore(), DELTA,
            "Ineligible models must not contribute to total score"
        );
    }

    @Test
    void testGetFleetStatisticsThrowsWhenPromptsAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.getFleetStatistics(null),
            "GetFleetStatistics must not accept null prompts"
        );
    }

    @Test
    void testGetFleetStatisticsThrowsWhenPromptsContainNull() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(prompt);
        prompts.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.getFleetStatistics(prompts),
            "GetFleetStatistics must not accept prompts containing null"
        );
    }

    @Test
    void testGetFleetStatisticsWhenRegistryAndPromptsAreEmpty() {
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(0, result.totalModels(),
            "Total models must be zero when registry is empty"
        );
        assertNull(result.mostCommonCapability(),
            "Most common capability must be null when registry is empty"
        );
        assertNull(result.mostDemandedCapability(),
            "Most demanded capability must be null when prompts are empty"
        );
        assertNull(result.cheapestModelId(),
            "Cheapest model ID must be null when registry is empty"
        );
        assertEquals(0.0, result.averageContextWindow(), DELTA,
            "Average context window must be zero when registry is empty"
        );
    }

    @Test
    void testGetFleetStatisticsBreaksCapabilityTiesByEnumOrder() {
        Model model = createModel("model1", Set.of(Capability.CODING, Capability.AUDIO));

        orchestrator.registerModel(model);

        Prompt audioPrompt = new Prompt(
            "prompt2", Set.of(Capability.AUDIO), 1000, new BigDecimal("2.0"), 500
        );

        FleetStatistics result = orchestrator.getFleetStatistics(List.of(audioPrompt, prompt));

        assertEquals(Capability.CODING, result.mostCommonCapability(),
            "Most common capability ties must be resolved by enum order"
        );
        assertEquals(Capability.CODING, result.mostDemandedCapability(),
            "Most demanded capability ties must be resolved by enum order"
        );
    }

    @Test
    void testGetFleetStatisticsBreaksCostTiesByModelId() {
        Model model1 = createModel("alpha", Set.of(Capability.CODING));
        Model model2 = createModel("beta", Set.of(Capability.CODING));

        orchestrator.registerModel(model2);
        orchestrator.registerModel(model1);

        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals("alpha", result.cheapestModelId(),
            "Cheapest model ties must be resolved by model ID"
        );
    }

    @Test
    void testAnalyzeCapabilityGapsThrowsWhenPromptsAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.analyzeCapabilityGaps(null, 5),
            "AnalyzeCapabilityGaps must not accept null prompts"
        );
    }

    @Test
    void testAnalyzeCapabilityGapsThrowsWhenLimitIsInvalid() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.analyzeCapabilityGaps(List.of(prompt), 0),
            "AnalyzeCapabilityGaps must not accept non-positive limit"
        );
    }

    @Test
    void testAnalyzeCapabilityGapsReturnsEmptyListWhenNoCapabilitiesAreMissing() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertTrue(result.isEmpty(), "Capability gaps must be empty when all required capabilities are available");
    }

    @Test
    void testAnalyzeCapabilityGapsReturnsMissingCapability() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        Prompt audioPrompt = createPrompt("prompt2", Set.of(Capability.CODING, Capability.AUDIO));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(audioPrompt), 5);

        assertEquals(List.of(new CapabilityGap(Capability.AUDIO, 1)), result,
            "AnalyzeCapabilityGaps must identify the missing capability"
        );
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresModelsWithUnsatisfiedResourceConstraints() {
        Model expensiveModel = createModel(
            "model1", Set.of(Capability.CODING), "5.0", 200, 2000, 0.8, 10
        );

        orchestrator.registerModel(expensiveModel);

        Prompt audioPrompt = createPrompt("prompt2", Set.of(Capability.CODING, Capability.AUDIO));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(audioPrompt), 5);

        assertTrue(result.isEmpty(),
            "Adding a capability must not unlock prompts with unsatisfied resource constraints");
    }

    @Test
    void testAnalyzeCapabilityGapsReturnsGapsSortedByUnlockedPromptCount() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        Prompt prompt1 = createPrompt("prompt1", Set.of(Capability.AUDIO));
        Prompt prompt2 = createPrompt("prompt2", Set.of(Capability.AUDIO));
        Prompt prompt3 = createPrompt("prompt3", Set.of(Capability.VISION));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt3, prompt1, prompt2), 5);

        assertEquals(
            List.of(new CapabilityGap(Capability.AUDIO, 2), new CapabilityGap(Capability.VISION, 1)), result,
            "Capability gaps must be sorted by unlocked prompt count in descending order"
        );
    }

    @Test
    void testAnalyzeCapabilityGapsRespectsLimit() {
        orchestrator.registerModel(createModel("model1", Set.of(Capability.CODING)));

        Prompt prompt1 = createPrompt("prompt1", Set.of(Capability.AUDIO));
        Prompt prompt2 = createPrompt("prompt2", Set.of(Capability.AUDIO));
        Prompt prompt3 = createPrompt("prompt3", Set.of(Capability.VISION));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt1, prompt2, prompt3), 1);

        assertEquals(List.of(new CapabilityGap(Capability.AUDIO, 2)), result,
            "AnalyzeCapabilityGaps must return at most limit capability gaps"
        );
    }
}
