# Limitations and Follow-up Risks

1. **Volatile storage:** all learners, offerings, enrollments, and waitlist entries are lost on restart.
2. **Single-JVM concurrency:** `ReentrantLock` protects this service instance only; it is not distributed coordination.
3. **Prerequisite data trust:** completed course IDs are stored directly on the learner record; there is no transcript source.
4. **Re-evaluation scope:** waitlists are reconciled after learner updates and during enrollment/drop operations. There is no background scheduler, so changes outside these triggers remain pending until the next trigger.
5. **Volatile learner mutations:** learner creation and updates are interactive but remain in memory only and are lost on restart.
6. **No REST API:** deliberately excluded because the requested deliverable is a CLI.
7. **No authentication or authorization:** learner IDs are supplied directly.
8. **Operational scope:** no database, structured logging, metrics, deployment, or recovery mechanisms.
