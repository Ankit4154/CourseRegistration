package com.assessment.registration.model;

import java.util.Objects;
import java.util.Set;

public record Learner(String learnerId, String name, Set<String> completedCourseIds) {
    public Learner {
        learnerId = requireText(learnerId, "learnerId");
        name = requireText(name, "name");
        completedCourseIds = Set.copyOf(
                Objects.requireNonNull(completedCourseIds, "completedCourseIds"));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
