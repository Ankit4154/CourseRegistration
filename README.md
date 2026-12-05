# Course Registration — Spring Boot CLI

A bounded Java 21 / Spring Boot command-line application implementing enrollment, dropping, and FIFO waitlist promotion for a course offering. Spring Boot manages dependency injection and application lifecycle; the application intentionally does not expose REST endpoints.

## Technology

- Java 21
- Spring Boot 3.5.0
- Maven
- JUnit 5 / Spring Boot Test
- In-memory repositories
- `ReentrantLock` for atomic state transitions within one JVM

## Business assumptions

- A learner must have completed **all** prerequisite course IDs.
- An initially ineligible learner is rejected and is not added to the waitlist.
- If a learner on the waitlist becomes ineligible before promotion, they are skipped but retained in their original relative position.
- Promotion selects the earliest currently eligible learner.
- Duplicate enrollment/waitlist requests do not create duplicate records.
- A learner cannot be both enrolled and waitlisted in one offering.
- A service-level lock serializes enrollment and drop/promotion operations within this JVM.
- Data is volatile and resets when the application exits.

## Prerequisites

- JDK 21+
- Maven 3.9+

## Run tests

```bash
mvn clean test
```

## Package

```bash
mvn clean package
```

## Run the CLI

```bash
java -jar target/course-registration-1.0.0.jar
```

The application runs as a non-web Spring Boot process. It loads sample data and starts an interactive terminal menu. Use options 7 and 8 to create or update learners; completed course IDs are entered as comma- or semicolon-separated values.

## Sample data

- Offering: `1` — Advanced Java
- Capacity: 2
- Prerequisites: `JAVA-BASICS` and `OOP`
- Learners: `1` through `6`

Learners `5` and `6` are missing prerequisites, so the CLI can demonstrate prerequisite rejection.

## Package layout

```text
com.assessment.registration
├── CourseRegistrationApplication.java
├── cli/
│   └── RegistrationCliRunner.java
├── config/
│   └── SampleDataInitializer.java
├── model/
│   ├── Learner.java
│   ├── Course.java
│   └── CourseOffering.java
├── repository/
│   ├── LearnerRepository.java
│   └── OfferingRepository.java
├── result/
│   ├── EnrollmentStatus.java
│   ├── EnrollmentResult.java
│   ├── DropStatus.java
│   └── DropResult.java
└── service/
    └── EnrollmentService.java
```

## Scope limitations

- No database or durable state.
- Locking is local to one application instance; it does not coordinate multiple JVMs.
- Prerequisite completion is supplied as learner data; no transcript integration exists.
- No REST API, authentication, frontend, deployment, or course catalog workflow.
- The CLI seeds one example offering and a small set of learners.
