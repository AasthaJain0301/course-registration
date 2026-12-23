# Course waitlist design

## Overview

The application exposes one in-memory offering using clearly labeled generic demo metadata: ID `DEMO-COURSE`, title `Demo course offering`, capacity two, and no required prerequisites by default. These are implementation defaults, not facts taken from the assessment. The REST controller delegates state changes to `CourseOfferingService`.

## API

- `GET /api/courses/{courseId}` returns offering metadata, enrolled learner IDs, and waitlist IDs in FIFO order.
- `POST /api/courses/{courseId}/enroll` accepts `{"learnerId":"learner-1","completedPrerequisites":[]}`. It returns `ENROLLED` when a seat is available or `WAITLISTED` otherwise. The configured prerequisite set is empty in the demo offering.
- `DELETE /api/courses/{courseId}/enrollments/{learnerId}` drops an enrolled learner and returns `204`; any newly available seat is processed before returning.

Unknown courses and learners return `404`; malformed input returns `400`; duplicate enrollment returns `409`; missing prerequisites return `422`.

## State and concurrency

The offering service stores enrollments in insertion order and waitlist entries in an FIFO deque. A single private lock protects snapshots and each complete state transition, including dropping a learner and promoting the next eligible waitlisted learner. Promotion removes ineligible entries and continues through the queue until a seat is filled or the queue is empty. State resets when the process restarts.

## Invariants

- **Capacity:** The number enrolled never exceeds the offering capacity. New learners join the waitlist when all seats are occupied, and a drop is followed by promotion before the state change completes.
- **Uniqueness:** A learner ID can appear at most once across enrolled learners and the waitlist. A duplicate request leaves both collections unchanged.
- **FIFO promotion:** Promotion considers waitlist entries in arrival order. Ineligible learners are removed, then checking continues in the same order until the open seat is filled or no candidates remain.

## Eligibility

The enrollment request supplies the learner's completed prerequisite IDs. The service checks them before either enrollment or waitlisting and retains that set for promotion eligibility checks. Tests use a package-private service constructor to configure prerequisites and test-only reflection to inject an ineligible queued entry; neither adds a public API. The application API has no prerequisite update or waitlist cancellation operation.
