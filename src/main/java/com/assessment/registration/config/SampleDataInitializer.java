package com.assessment.registration.config;

import com.assessment.registration.model.Course;
import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.model.Learner;
import com.assessment.registration.repository.LearnerRepository;
import com.assessment.registration.repository.OfferingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Order(1)
public class SampleDataInitializer implements CommandLineRunner {
    private final LearnerRepository learnerRepository;
    private final OfferingRepository offeringRepository;

    public SampleDataInitializer(LearnerRepository learnerRepository,
                                 OfferingRepository offeringRepository) {
        this.learnerRepository = learnerRepository;
        this.offeringRepository = offeringRepository;
    }

    @Override
    public void run(String... args) {
        learnerRepository.save(new Learner("1", "Asha", Set.of("JAVA-BASICS", "OOP")));
        learnerRepository.save(new Learner("2", "Ravi", Set.of("JAVA-BASICS", "OOP")));
        learnerRepository.save(new Learner("3", "Ankit", Set.of("JAVA-BASICS", "OOP")));
        learnerRepository.save(new Learner("4", "Meera", Set.of("JAVA-BASICS", "OOP")));
        learnerRepository.save(new Learner("5", "Arjun", Set.of("OOP")));
        learnerRepository.save(new Learner("6", "Nisha", Set.of()));


        Course advancedJava = new Course("ADV-JAVA", "Advanced Java",
                Set.of("JAVA-BASICS", "OOP"));

        offeringRepository.save(new CourseOffering("1", advancedJava, 2));
    }
}
