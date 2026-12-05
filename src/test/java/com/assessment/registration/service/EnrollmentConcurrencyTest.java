package com.assessment.registration.service;

import com.assessment.registration.model.*;
import com.assessment.registration.repository.*;
import com.assessment.registration.result.EnrollmentStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentConcurrencyTest {
    @Test
    void concurrentEnrollmentsNeverExceedCapacity() throws Exception {
        int capacity = 7;
        int learnerCount = 80;
        LearnerRepository learners = new LearnerRepository();
        OfferingRepository offerings = new OfferingRepository();

        for (int i = 0; i < learnerCount; i++) {
            learners.save(new Learner("L" + i, "Learner " + i, Set.of("P1", "P2")));
        }

        offerings.save(new CourseOffering("O1",
                new Course("C1", "Course", Set.of("P1", "P2")), capacity));
        EnrollmentService service = new EnrollmentService(learners, offerings);

        ExecutorService executor = Executors.newFixedThreadPool(16);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentStatus>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < learnerCount; i++) {
                String learnerId = "L" + i;
                futures.add(executor.submit(() -> {
                    start.await();
                    return service.enroll(learnerId, "O1").status();
                }));
            }

            start.countDown();

            int enrolled = 0;
            int waitlisted = 0;
            for (Future<EnrollmentStatus> future : futures) {
                EnrollmentStatus status = future.get(5, TimeUnit.SECONDS);
                if (status == EnrollmentStatus.ENROLLED) enrolled++;
                if (status == EnrollmentStatus.WAITLISTED) waitlisted++;
            }

            CourseOffering offering = offerings.findById("O1").orElseThrow();
            assertEquals(capacity, enrolled);
            assertEquals(learnerCount - capacity, waitlisted);
            assertEquals(capacity, offering.enrolledCount());
            assertEquals(learnerCount - capacity, offering.waitlistCount());
            assertTrue(offering.enrolledCount() <= offering.capacity());
        } finally {
            executor.shutdownNow();
        }
    }
}
