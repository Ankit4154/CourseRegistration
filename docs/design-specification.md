# Design Specification — Spring Boot Course Registration CLI

## 1. Scope

A non-web Spring Boot application implementing one bounded course-offering workflow: enrollment, drop, and FIFO promotion. The assessment's in-memory fallback is used because no starter project was supplied.

## 2. Application structure

- `CourseRegistrationApplication`: Spring Boot entry point.
- `RegistrationCliRunner`: interactive CLI, enabled by `app.cli.enabled=true`.
- `SampleDataInitializer`: seeds deterministic demonstration data.
- `EnrollmentService`: business rules and state transitions; registered as `@Service`.
- `LearnerRepository` and `OfferingRepository`: in-memory stores registered as `@Repository`.
- Domain models and result records: framework-independent Java types.

The application is configured with `spring.main.web-application-type=none`. No HTTP server or REST API is started.

## 3. Domain and prerequisite model

`Learner` contains a set of completed course IDs. `Course` contains a set of prerequisite course IDs. Eligibility is `completedCourseIds.containsAll(prerequisiteCourseIds)`: every prerequisite must be completed.

`CourseOffering` stores fixed capacity, enrolled IDs, and an ordered `LinkedHashSet` for waitlist membership. `LinkedHashSet` preserves FIFO insertion order while preventing duplicate waitlist entries.

## 4. Invariants

1. `0 <= enrolledCount <= capacity`.
2. No duplicate learner in enrolled membership.
3. No duplicate learner in the waitlist.
4. Enrolled and waitlisted sets are disjoint.
5. Enrollment and promotion require all prerequisites.
6. A promoted learner is removed from waitlist membership and added to enrolled membership.
7. Invalid operations do not partially mutate state.

## 5. Concurrency

A single `ReentrantLock` in `EnrollmentService` protects the complete check-and-update sequence for enrollment and drop/promotion. This makes these operations atomic for threads using this service instance within one JVM. The design favors correctness and simplicity for the bounded assessment over maximum write parallelism.

## 6. Persistence and limitations

Repositories use in-memory maps. State is lost on restart. The lock is not a distributed lock and does not coordinate multiple processes. A multi-instance persistent implementation would require database transactions and a database-level concurrency strategy.
