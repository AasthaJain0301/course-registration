# Limitations

- The generic demo offering has capacity two and no required prerequisites by default; there is no course creation or runtime configuration API.
- Enrollment and waitlist state lives only in process memory and is lost on restart. Multiple application instances do not share state.
- The caller supplies completed prerequisite IDs; the service does not authenticate learners or verify those claims against a registrar.
- Prerequisite completion cannot be updated after enrollment or waitlisting. Promotion rechecks the saved completion set, but there is no external eligibility source that can change it.
- The API intentionally has no waitlist cancellation, persistence, authentication, frontend, or administrative operations.
