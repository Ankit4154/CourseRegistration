package com.assessment.registration.model;

import java.util.Objects;
import java.util.Set;

public record Course(String courseId, String courseName, Set<String> prerequisiteCourseIds) {
    public Course {
        courseId = requireText(courseId, "courseId");
        courseName = requireText(courseName, "courseName");
        prerequisiteCourseIds = Set.copyOf(
                Objects.requireNonNull(prerequisiteCourseIds, "prerequisiteCourseIds"));
        if (prerequisiteCourseIds.contains(courseId)) {
            throw new IllegalArgumentException("A course cannot be its own prerequisite");
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
