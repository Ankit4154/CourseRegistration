package com.assessment.registration.cli;

import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.model.Learner;
import com.assessment.registration.repository.LearnerRepository;
import com.assessment.registration.repository.OfferingRepository;
import com.assessment.registration.result.DropResult;
import com.assessment.registration.result.EnrollmentResult;
import com.assessment.registration.service.EnrollmentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;

@Component
@Order(2)
@ConditionalOnProperty(name = "app.cli.enabled", havingValue = "true", matchIfMissing = true)
public class RegistrationCliRunner implements CommandLineRunner {
    private final LearnerRepository learners;
    private final OfferingRepository offerings;
    private final EnrollmentService enrollmentService;

    public RegistrationCliRunner(LearnerRepository learners,
                                 OfferingRepository offerings,
                                 EnrollmentService enrollmentService) {
        this.learners = learners;
        this.offerings = offerings;
        this.enrollmentService = enrollmentService;
    }

    @Override
    public void run(String... args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                if (!scanner.hasNextLine()) break;
                String choice = scanner.nextLine().trim().toLowerCase();

                switch (choice) {
                    case "1" -> listLearners();
                    case "2" -> viewOfferings();
                    case "3" -> enroll(scanner);
                    case "4" -> drop(scanner);
                    case "5" -> viewWaitlistAndEnrolled(scanner);
                    case "6" -> running = false;
                    case "7", "create", "create learner" -> createLearner(scanner);
                    case "8", "update", "update learner" -> updateLearner(scanner);
                    default -> System.out.println("Invalid option. Choose 1-8.");
                }
            }
        }
        System.out.println("Course Registration CLI stopped.");
    }

    private void printMenu() {
        System.out.println("\n=================================");
        System.out.println("      COURSE REGISTRATION");
        System.out.println("=================================");
        System.out.println("1. List learners");
        System.out.println("2. View course offerings");
        System.out.println("3. Enroll learner");
        System.out.println("4. Drop learner");
        System.out.println("5. View waitlisted & enrolled learners");
        System.out.println("6. Exit");
        System.out.println("7. Create learner");
        System.out.println("8. Update learner");
    }

    private void listLearners() {
        learners.findAll().forEach(learner -> System.out.printf(
                "%s - %s | completed courses: %s%n",
                learner.learnerId(), learner.name(), learner.completedCourseIds()));
    }

    private void viewOfferings() {
        offerings.findAll().forEach(this::printOffering);
    }

    private void printOffering(CourseOffering offering) {
        System.out.printf("%s - %s | capacity: %d | enrolled: %d | waitlist: %d | prerequisites: %s%n",
                offering.offeringId(), offering.course().courseName(), offering.capacity(),
                offering.enrolledCount(), offering.waitlistCount(),
                offering.course().prerequisiteCourseIds());
    }

    private void enroll(Scanner scanner) {
        String learnerId = readLine(scanner, "Learner ID: ");
        String offeringId = readLine(scanner, "Offering ID: ");
        EnrollmentResult result = enrollmentService.enroll(learnerId, offeringId);
        System.out.println(result.status() + ": " + result.message());
    }

    private void drop(Scanner scanner) {
        String learnerId = readLine(scanner, "Learner ID: ");
        String offeringId = readLine(scanner, "Offering ID: ");
        DropResult result = enrollmentService.drop(learnerId, offeringId);
        System.out.println(result.status() + ": " + result.message());
        if (!result.skippedIneligibleLearnerIds().isEmpty()) {
            System.out.println("Currently ineligible learners retained in queue: "
                    + result.skippedIneligibleLearnerIds());
        }
    }

    public void createLearner(Scanner scanner) {
        String learnerId = readLine(scanner, "Learner ID: ");
        String name = readLine(scanner, "Learner name: ");
        Set<String> completedCourseIds = readCompletedCourseIds(scanner);

        try {
            Learner learner = new Learner(learnerId, name, completedCourseIds);
            learners.create(learner);
            System.out.println("Learner created: " + learner.learnerId());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create learner: " + e.getMessage());
        }
    }

    public void updateLearner(Scanner scanner) {
        String learnerId = readLine(scanner, "Learner ID: ");
        if (learners.findById(learnerId).isEmpty()) {
            System.out.println("Learner not found: " + learnerId);
            return;
        }

        String name = readLine(scanner, "Learner name: ");
        Set<String> completedCourseIds = readCompletedCourseIds(scanner);

        try {
            Learner learner = new Learner(learnerId, name, completedCourseIds);
            learners.update(learner);
            enrollmentService.reconcileWaitlists();
            System.out.println("Learner updated: " + learner.learnerId());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not update learner: " + e.getMessage());
        }
    }

    private Set<String> readCompletedCourseIds(Scanner scanner) {
        String input = readLine(scanner,
                "Completed course IDs (comma-separated, blank for none): ");
        if (input.isBlank()) return Set.of();

        Set<String> courseIds = new LinkedHashSet<>();
        Arrays.stream(input.split("[,;]"))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .forEach(courseIds::add);
        return Set.copyOf(courseIds);
    }

    private void viewWaitlistAndEnrolled(Scanner scanner) {
        String offeringId = readLine(scanner, "Offering ID: ");
        offerings.findById(offeringId).ifPresentOrElse(offering -> {
            System.out.println("Waitlist (FIFO): " + offering.waitlistLearnerIds());
            System.out.printf("Enrolled (%d/%d): %s%n",
                    offering.enrolledCount(), offering.capacity(),
                    offering.enrolledLearnerIds());
        }, () -> System.out.println("Offering not found: " + offeringId));
    }

    private String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
