package com.assessment.registration.service;

import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.model.Learner;
import com.assessment.registration.repository.LearnerRepository;
import com.assessment.registration.repository.OfferingRepository;
import com.assessment.registration.result.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class EnrollmentService {
    private final LearnerRepository learnerRepository;
    private final OfferingRepository offeringRepository;

    // Serializes compound state transitions inside this application instance.
    private final ReentrantLock stateLock = new ReentrantLock();

    public EnrollmentService(LearnerRepository learnerRepository,
                             OfferingRepository offeringRepository) {
        this.learnerRepository = learnerRepository;
        this.offeringRepository = offeringRepository;
    }

    public EnrollmentResult enroll(String learnerId, String offeringId) {
        stateLock.lock();
        try {
            Optional<Learner> learnerOptional = learnerRepository.findById(learnerId);
            if (learnerOptional.isEmpty()) {
                return new EnrollmentResult(EnrollmentStatus.LEARNER_NOT_FOUND,
                        "Learner not found: " + learnerId);
            }

            Optional<CourseOffering> offeringOptional = offeringRepository.findById(offeringId);
            if (offeringOptional.isEmpty()) {
                return new EnrollmentResult(EnrollmentStatus.OFFERING_NOT_FOUND,
                        "Offering not found: " + offeringId);
            }

            Learner learner = learnerOptional.get();
            CourseOffering offering = offeringOptional.get();

            promoteAvailableSeats(offering);

            if (offering.isEnrolled(learnerId)) {
                return new EnrollmentResult(EnrollmentStatus.ALREADY_ENROLLED,
                        "Learner is already enrolled in this offering.");
            }
            if (offering.isWaitlisted(learnerId)) {
                return new EnrollmentResult(EnrollmentStatus.ALREADY_WAITLISTED,
                        "Learner is already on this offering's waitlist.");
            }
            if (!isEligible(learner, offering)) {
                return new EnrollmentResult(EnrollmentStatus.PREREQUISITE_NOT_MET,
                        "Learner has not completed all prerequisites: "
                                + offering.course().prerequisiteCourseIds());
            }

            if (offering.availableSeats() > 0) {
                offering.addEnrolled(learnerId);
                return new EnrollmentResult(EnrollmentStatus.ENROLLED,
                        "Learner " + learnerId + " enrolled successfully.");
            }

            offering.addWaitlisted(learnerId);
            return new EnrollmentResult(EnrollmentStatus.WAITLISTED,
                    "Course is full. Learner " + learnerId + " added to the waitlist.");
        } finally {
            stateLock.unlock();
        }
    }

    public DropResult drop(String learnerId, String offeringId) {
        stateLock.lock();
        try {
            if (learnerRepository.findById(learnerId).isEmpty()) {
                return failedDrop(DropStatus.LEARNER_NOT_FOUND, "Learner not found: " + learnerId);
            }

            Optional<CourseOffering> offeringOptional = offeringRepository.findById(offeringId);
            if (offeringOptional.isEmpty()) {
                return failedDrop(DropStatus.OFFERING_NOT_FOUND, "Offering not found: " + offeringId);
            }

            CourseOffering offering = offeringOptional.get();
            if (!offering.removeEnrolled(learnerId)) {
                return failedDrop(DropStatus.NOT_ENROLLED,
                        "Learner " + learnerId + " is not enrolled in this offering.");
            }

            Promotion promotion = promoteFirstEligible(offering);
            String message = promotion.promotedLearnerId()
                    .map(id -> "Learner dropped. Learner " + id + " was promoted from the waitlist.")
                    .orElse("Learner dropped. No eligible learner was available for promotion.");

            return new DropResult(DropStatus.DROPPED, message,
                    promotion.promotedLearnerId(), promotion.skippedLearnerIds());
        } finally {
            stateLock.unlock();
        }
    }

    public void reconcileWaitlists() {
        stateLock.lock();
        try {
            for (CourseOffering offering : offeringRepository.findAll()) {
                promoteAvailableSeats(offering);
            }
        } finally {
            stateLock.unlock();
        }
    }

    private void promoteAvailableSeats(CourseOffering offering) {
        while (offering.availableSeats() > 0 && offering.waitlistCount() > 0) {
            Promotion promotion = promoteFirstEligible(offering);
            if (promotion.promotedLearnerId().isEmpty()) {
                break;
            }
        }
    }

    private Promotion promoteFirstEligible(CourseOffering offering) {
        List<String> originalQueue = offering.waitlistLearnerIds();
        List<String> remaining = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        String promoted = null;

        for (String learnerId : originalQueue) {
            Learner learner = learnerRepository.findById(learnerId).orElseThrow();

            if (promoted == null && isEligible(learner, offering)) {
                offering.addEnrolled(learnerId);
                promoted = learnerId;
            } else {
                remaining.add(learnerId);
                if (!isEligible(learner, offering)) {
                    skipped.add(learnerId);
                }
            }
        }

        if (promoted != null) {
            offering.replaceWaitlist(remaining);
        }

        return new Promotion(Optional.ofNullable(promoted), skipped);
    }

    private boolean isEligible(Learner learner, CourseOffering offering) {
        return learner.completedCourseIds()
                .containsAll(offering.course().prerequisiteCourseIds());
    }

    private DropResult failedDrop(DropStatus status, String message) {
        return new DropResult(status, message, Optional.empty(), List.of());
    }

    private record Promotion(Optional<String> promotedLearnerId,
                             List<String> skippedLearnerIds) {
    }
}
