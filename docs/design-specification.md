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

## 5. Enrollment workflow

```mermaid
flowchart TD
    A[CLI submits learner and offering IDs] --> B[EnrollmentService acquires state lock]
    B --> C{Learner exists}
    C -->|No| D[Return LEARNER_NOT_FOUND]
    C -->|Yes| E{Offering exists}
    E -->|No| F[Return OFFERING_NOT_FOUND]
    E -->|Yes| G[Reconcile available waitlist seats]
    G --> H{Learner already enrolled}
    H -->|Yes| I[Return ALREADY_ENROLLED]
    H -->|No| J{Learner already waitlisted}
    J -->|Yes| K[Return ALREADY_WAITLISTED]
    J -->|No| L{Learner completed prerequisites}
    L -->|No| M[Return PREREQUISITE_NOT_MET]
    L -->|Yes| N{Seat available}
    N -->|Yes| O[Add learner to enrolled set]
    O --> P[Return ENROLLED]
    N -->|No| Q[Append learner to waitlist]
    Q --> R[Return WAITLISTED]
    D --> S[Release state lock]
    F --> S
    I --> S
    K --> S
    M --> S
    P --> S
    R --> S
```

## 6. Drop and promotion workflow

```mermaid
flowchart TD
    A[CLI submits learner and offering IDs] --> B[EnrollmentService acquires state lock]
    B --> C{Learner exists}
    C -->|No| D[Return LEARNER_NOT_FOUND]
    C -->|Yes| E{Offering exists}
    E -->|No| F[Return OFFERING_NOT_FOUND]
    E -->|Yes| G{Learner is enrolled}
    G -->|No| H[Return NOT_ENROLLED]
    G -->|Yes| I[Remove learner from enrolled set]
    I --> J{Waitlist has entries}
    J -->|No| K[Return DROPPED without promotion]
    J -->|Yes| L[Scan waitlist in FIFO order]
    L --> M{Next learner eligible}
    M -->|No| N[Retain learner in queue]
    N --> L
    M -->|Yes| O[Remove learner from waitlist]
    O --> P[Add learner to enrolled set]
    P --> Q[Return DROPPED with promoted learner ID]
    D --> R[Release state lock]
    F --> R
    H --> R
    K --> R
    Q --> R
```

## 7. Concurrency

A single `ReentrantLock` in `EnrollmentService` protects the complete check-and-update sequence for enrollment and drop/promotion. This makes these operations atomic for threads using this service instance within one JVM. The design favors correctness and simplicity for the bounded assessment over maximum write parallelism.

## 8. Persistence and limitations

Repositories use in-memory maps. State is lost on restart. The lock is not a distributed lock and does not coordinate multiple processes. A multi-instance persistent implementation would require database transactions and a database-level concurrency strategy.
