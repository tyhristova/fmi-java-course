package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.routing.EligibilityChecker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FleetAnalyzer {
    private final EligibilityChecker eligibilityChecker = new EligibilityChecker();

    public FleetStatistics getFleetStatistics(Collection<Model> models, List<Prompt> observedPrompts) {
        if (models == null) {
            throw new IllegalArgumentException("Models must not be null");
        }

        validatePrompts(observedPrompts);

        Capability mostCommonCapability = findMostFrequentCapability(countModelCapabilities(models));

        Capability mostDemandedCapability = findMostFrequentCapability(countPromptCapabilities(observedPrompts));

        String cheapestModelId = findCheapestModelId(models);
        double averageContextWindow = calculateAverageContextWindow(models);

        return new FleetStatistics(
            models.size(),
            mostCommonCapability,
            mostDemandedCapability,
            cheapestModelId,
            averageContextWindow
        );
    }

    public List<CapabilityGap> analyzeCapabilityGaps(Collection<Model> models, List<Prompt> prompts, int limit) {
        if (models == null || limit <= 0) {
            throw new IllegalArgumentException("Invalid models or limit");
        }
        validatePrompts(prompts);

        Set<Capability> fleetCapabilities = collectFleetCapabilities(models);
        Map<Capability, Integer> gapCounts = new EnumMap<>(Capability.class);

        for (Prompt prompt : prompts) {
            Set<Capability> missingCapabilities = EnumSet.copyOf(prompt.requiredCapabilities());

            missingCapabilities.removeAll(fleetCapabilities);

            if (missingCapabilities.size() != 1) {
                continue;
            }

            Capability missingCapability = missingCapabilities.iterator().next();

            if (canUnlockPrompt(models, prompt, missingCapability)) {
                gapCounts.put(missingCapability, gapCounts.getOrDefault(missingCapability, 0) + 1);
            }
        }

        List<CapabilityGap> gaps = createCapabilityGaps(gapCounts);
        gaps.sort(new CapabilityGapComparator());

        return List.copyOf(gaps.subList(0, Math.min(limit, gaps.size())));
    }

    private void validatePrompts(List<Prompt> prompts) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts must not be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts must not contain null");
            }
        }
    }

    private Map<Capability, Integer> countModelCapabilities(Collection<Model> models) {
        Map<Capability, Integer> counts = new EnumMap<>(Capability.class);

        for (Model model : models) {
            for (Capability capability : model.capabilities()) {
                counts.put(capability, counts.getOrDefault(capability, 0) + 1);
            }
        }

        return counts;
    }

    private Map<Capability, Integer> countPromptCapabilities(List<Prompt> prompts) {
        Map<Capability, Integer> counts = new EnumMap<>(Capability.class);

        for (Prompt prompt : prompts) {
            for (Capability capability : prompt.requiredCapabilities()) {
                counts.put(capability, counts.getOrDefault(capability, 0) + 1);
            }
        }

        return counts;
    }

    private Capability findMostFrequentCapability(Map<Capability, Integer> counts) {
        Capability mostFrequent = null;
        int maxCount = 0;

        for (Capability capability : Capability.values()) {
            int count = counts.getOrDefault(capability, 0);

            if (count > maxCount) {
                maxCount = count;
                mostFrequent = capability;
            }
        }

        return mostFrequent;
    }

    private String findCheapestModelId(Collection<Model> models) {
        Model cheapestModel = null;

        for (Model model : models) {
            if (cheapestModel == null) {
                cheapestModel = model;
                continue;
            }

            int costComparison = model.costPerKToken()
                .compareTo(cheapestModel.costPerKToken());

            if (costComparison < 0 || (costComparison == 0 && model.id().compareTo(cheapestModel.id()) < 0)) {
                cheapestModel = model;
            }
        }

        return cheapestModel == null ? null : cheapestModel.id();
    }

    private double calculateAverageContextWindow(Collection<Model> models) {
        if (models.isEmpty()) {
            return 0.0;
        }

        long totalContextWindow = 0;

        for (Model model : models) {
            totalContextWindow += model.contextWindowTokens();
        }

        return (double) totalContextWindow / models.size();
    }

    private Set<Capability> collectFleetCapabilities(Collection<Model> models) {
        Set<Capability> capabilities = EnumSet.noneOf(Capability.class);

        for (Model model : models) {
            capabilities.addAll(model.capabilities());
        }

        return capabilities;
    }

    private boolean canUnlockPrompt(Collection<Model> models, Prompt prompt, Capability missingCapability) {
        Set<Capability> remainingCapabilities = EnumSet.copyOf(prompt.requiredCapabilities());

        remainingCapabilities.remove(missingCapability);

        for (Model model : models) {
            if (eligibilityChecker.satisfiesResourceConstraints(model, prompt)
                && model.capabilities().containsAll(remainingCapabilities)) {
                return true;
            }
        }

        return false;
    }

    private List<CapabilityGap> createCapabilityGaps(Map<Capability, Integer> gapCounts) {
        List<CapabilityGap> gaps = new ArrayList<>();

        for (Map.Entry<Capability, Integer> entry : gapCounts.entrySet()) {
            gaps.add(new CapabilityGap(entry.getKey(), entry.getValue()));
        }

        return gaps;
    }
}
