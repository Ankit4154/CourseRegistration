package com.assessment.registration.model;

import java.util.*;

public final class CourseOffering {
    private final String offeringId;
    private final Course course;
    private final int capacity;
    private final LinkedHashSet<String> enrolledLearnerIds = new LinkedHashSet<>();
    private final LinkedHashSet<String> waitlist = new LinkedHashSet<>();

    public CourseOffering(String offeringId, Course course, int capacity) {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("offeringId must not be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater than zero");
        }
        this.offeringId = offeringId.trim();
        this.course = Objects.requireNonNull(course, "course");
        this.capacity = capacity;
    }

    public String offeringId() { return offeringId; }
    public Course course() { return course; }
    public int capacity() { return capacity; }
    public int enrolledCount() { return enrolledLearnerIds.size(); }
    public int waitlistCount() { return waitlist.size(); }
    public int availableSeats() { return capacity - enrolledLearnerIds.size(); }

    public Set<String> enrolledLearnerIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(enrolledLearnerIds));
    }

    public List<String> waitlistLearnerIds() {
        return List.copyOf(waitlist);
    }

    public boolean isEnrolled(String learnerId) {
        return enrolledLearnerIds.contains(learnerId);
    }

    public boolean isWaitlisted(String learnerId) {
        return waitlist.contains(learnerId);
    }

    /*
     * Mutators are public because the service is in a different package.
     * They are intended to be called only by EnrollmentService while holding
     * its state lock. Keeping all transitions in the service is a key invariant.
     */
    public boolean addEnrolled(String learnerId) {
        return enrolledLearnerIds.add(learnerId);
    }

    public boolean removeEnrolled(String learnerId) {
        return enrolledLearnerIds.remove(learnerId);
    }

    public boolean addWaitlisted(String learnerId) {
        return waitlist.add(learnerId);
    }

    public void replaceWaitlist(List<String> learnerIds) {
        waitlist.clear();
        for (String learnerId : learnerIds) {
            if (!waitlist.add(learnerId)) {
                throw new IllegalStateException("Duplicate learner in waitlist: " + learnerId);
            }
        }
    }
}
