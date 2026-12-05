package com.assessment.registration.result;

import java.util.List;
import java.util.Optional;

public record DropResult(
        DropStatus status,
        String message,
        Optional<String> promotedLearnerId,
        List<String> skippedIneligibleLearnerIds) {

    public DropResult {
        promotedLearnerId = promotedLearnerId == null ? Optional.empty() : promotedLearnerId;
        skippedIneligibleLearnerIds = List.copyOf(skippedIneligibleLearnerIds);
    }

    public boolean successful() {
        return status == DropStatus.DROPPED;
    }
}
