package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;

import java.util.Comparator;

public class CapabilityGapComparator implements Comparator<CapabilityGap> {
    @Override
    public int compare(CapabilityGap first, CapabilityGap second) {
        int countComparison = Integer.compare(
            second.unlockedPromptCount(), first.unlockedPromptCount()
        );

        if (countComparison != 0) {
            return countComparison;
        }

        return first.capability().compareTo(second.capability());
    }
}
