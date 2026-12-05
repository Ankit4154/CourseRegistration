# AI Usage and Verification Log

## Activity 1 — Assessment decomposition

**Prompt summary:** Asked for a step-by-step implementation plan for the supplied Course Waitlist assessment using Java, Spring Boot, and a CLI because no starter project was provided. Specifically instructed the AI (a) not to access links in the assessment file and (b) not to assume information; instead, it should ask clarifying questions.

**AI contribution:** Proposed a layered design and identified prerequisite and waitlist policy decisions. Created the Spring Boot application, used `CommandLineRunner` for the interactive CLI, added conditional CLI startup for tests, and added Spring context coverage.

**Candidate decision:** Selected support for multiple prerequisites and defined behavior for retaining and skipping ineligible waitlisted learners.

**Verification:** Inspected the component boundaries, lifecycle ordering, in-memory storage, service locking, and waitlist promotion behavior.

## Activity 2 — Learner and waitlist CLI improvements

**Prompt summary:** Requested interactive learner creation and updates, a combined waitlisted/enrolled learner view, and handling for waitlist eligibility changes.

**AI contribution:** Added repository create/update operations with duplicate and missing-learner validation, CLI menu options for learner mutations and a combined offering waitlist/enrollment view, and waitlist reconciliation after learner updates and during enrollment/drop operations.

**Candidate review required:** Confirm that create/update behavior, course-ID input parsing, reconciliation triggers, and combined menu numbering meet the intended workflow.

**Verification evidence:**

- [x] `mvn clean test` completed successfully.
- [x] Spring application context test passed.
- [x] Manual CLI enrollment and prerequisite-rejection walkthrough completed.
- [x] Manual full-capacity and waitlist walkthrough completed.
- [x] Manual drop and promotion walkthrough completed.
- [x] Ineligible learner retention and relative queue order implementation reviewed.
- [x] Learner modification, automatic promotion, and new-enrollment waitlist-recheck edge cases have dedicated tests.
- [x] Waitlist simplification to LinkedHashSet compiled successfully.
- [x] Concurrency test passed.
