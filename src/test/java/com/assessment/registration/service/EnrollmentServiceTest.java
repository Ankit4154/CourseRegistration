package com.assessment.registration.service;

import com.assessment.registration.model.*;
import com.assessment.registration.repository.*;
import com.assessment.registration.result.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentServiceTest {
    private LearnerRepository learners;
    private OfferingRepository offerings;
    private EnrollmentService service;

    @BeforeEach
    void setUp() {
        learners = new LearnerRepository();
        offerings = new OfferingRepository();
        learners.save(new Learner("L1", "One", Set.of("BASICS", "OOP")));
        learners.save(new Learner("L2", "Two", Set.of("BASICS", "OOP")));
        learners.save(new Learner("L3", "Three", Set.of("BASICS", "OOP")));
        learners.save(new Learner("L4", "Four", Set.of("BASICS", "OOP")));
        learners.save(new Learner("L5", "Five", Set.of("BASICS", "OOP")));
        offerings.save(new CourseOffering("O1",
                new Course("ADV", "Advanced", Set.of("BASICS", "OOP")), 2));
        service = new EnrollmentService(learners, offerings);
    }

    @Test
    void enrollsWhenCapacityIsAvailable() {
        assertEquals(EnrollmentStatus.ENROLLED, service.enroll("L1", "O1").status());
        assertEquals(1, offering().enrolledCount());
    }

    @Test
    void queuesEligibleLearnerWhenCourseIsFull() {
        service.enroll("L1", "O1");
        service.enroll("L2", "O1");
        assertEquals(EnrollmentStatus.WAITLISTED, service.enroll("L3", "O1").status());
        assertEquals(List.of("L3"), offering().waitlistLearnerIds());
    }

    @Test
    void rejectsLearnerMissingAnyPrerequisite() {
        learners.save(new Learner("BAD", "Missing OOP", Set.of("BASICS")));
        assertEquals(EnrollmentStatus.PREREQUISITE_NOT_MET,
                service.enroll("BAD", "O1").status());
        assertEquals(0, offering().enrolledCount());
        assertEquals(0, offering().waitlistCount());
    }

    @Test
    void preventsDuplicateEnrollmentAndDuplicateWaitlistEntries() {
        service.enroll("L1", "O1");
        assertEquals(EnrollmentStatus.ALREADY_ENROLLED,
                service.enroll("L1", "O1").status());

        service.enroll("L2", "O1");
        service.enroll("L3", "O1");
        assertEquals(EnrollmentStatus.ALREADY_WAITLISTED,
                service.enroll("L3", "O1").status());
        assertEquals(1, offering().waitlistCount());
    }

    @Test
    void reportsUnknownLearnerAndOffering() {
        assertEquals(EnrollmentStatus.LEARNER_NOT_FOUND,
                service.enroll("UNKNOWN", "O1").status());
        assertEquals(EnrollmentStatus.OFFERING_NOT_FOUND,
                service.enroll("L1", "UNKNOWN").status());
    }

    @Test
    void repeatedDropDoesNotChangeEnrollment() {
        service.enroll("L1", "O1");
        assertEquals(DropStatus.DROPPED, service.drop("L1", "O1").status());
        assertEquals(DropStatus.NOT_ENROLLED, service.drop("L1", "O1").status());
        assertEquals(0, offering().enrolledCount());
    }

    @Test
    void promotesEarliestEligibleAndKeepsIneligibleLearnerInOriginalPosition() {
        service.enroll("L1", "O1");
        service.enroll("L2", "O1");
        service.enroll("L3", "O1");
        service.enroll("L4", "O1");
        service.enroll("L5", "O1");

        // L3 is now ineligible; it must remain ahead of L5 after L4 is promoted.
        learners.save(new Learner("L3", "Three", Set.of("BASICS")));

        DropResult result = service.drop("L1", "O1");

        assertEquals("L4", result.promotedLearnerId().orElseThrow());
        assertEquals(List.of("L3", "L5"), offering().waitlistLearnerIds());
        assertTrue(offering().isEnrolled("L4"));
        assertTrue(offering().isWaitlisted("L3"));
        assertFalse(offering().isEnrolled("L3"));
        assertEquals(2, offering().enrolledCount());
    }

    @Test
    void automaticallyPromotesWaitlistedLearnerWhenLearnerBecomesEligible() {
        service.enroll("L1", "O1");
        service.enroll("L2", "O1");
        service.enroll("L3", "O1");

        learners.save(new Learner("L3", "Three", Set.of("BASICS")));
        assertEquals(DropStatus.DROPPED, service.drop("L1", "O1").status());
        assertTrue(offering().isWaitlisted("L3"));

        learners.save(new Learner("L3", "Three", Set.of("BASICS", "OOP")));
        service.reconcileWaitlists();

        assertTrue(offering().isEnrolled("L3"));
        assertFalse(offering().isWaitlisted("L3"));
        assertEquals(2, offering().enrolledCount());
    }

    @Test
    void enrollmentRechecksWaitlistBeforeAddingNewLearner() {
        service.enroll("L1", "O1");
        service.enroll("L2", "O1");
        service.enroll("L3", "O1");

        learners.save(new Learner("L3", "Three", Set.of("BASICS")));
        assertEquals(DropStatus.DROPPED, service.drop("L1", "O1").status());
        assertEquals(1, offering().availableSeats());

        learners.save(new Learner("L3", "Three", Set.of("BASICS", "OOP")));
        assertEquals(EnrollmentStatus.WAITLISTED, service.enroll("L4", "O1").status());

        assertTrue(offering().isEnrolled("L3"));
        assertTrue(offering().isWaitlisted("L4"));
        assertEquals(2, offering().enrolledCount());
    }

    @Test
    void leavesSeatAvailableWhenNoWaitlistedLearnerIsEligible() {
        service.enroll("L1", "O1");
        service.enroll("L2", "O1");
        service.enroll("L3", "O1");
        learners.save(new Learner("L3", "Three", Set.of()));

        DropResult result = service.drop("L1", "O1");

        assertTrue(result.promotedLearnerId().isEmpty());
        assertEquals(List.of("L3"), offering().waitlistLearnerIds());
        assertEquals(1, offering().enrolledCount());
        assertEquals(1, offering().availableSeats());
    }

    private CourseOffering offering() {
        return offerings.findById("O1").orElseThrow();
    }
}
