package com.assessment.registration;

import com.assessment.registration.repository.LearnerRepository;
import com.assessment.registration.repository.OfferingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "app.cli.enabled=false")
class CourseRegistrationApplicationTest {
    @Autowired
    private LearnerRepository learnerRepository;

    @Autowired
    private OfferingRepository offeringRepository;

    @Test
    void springContextStartsAndSampleDataIsInitialized() {
        assertTrue(learnerRepository.findById("1").isPresent());
        assertTrue(offeringRepository.findById("1").isPresent());
    }
}
