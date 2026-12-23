# AI use log

This log records the prompts, Codex suggestions, user decisions, and verification for this project.

## Planning prompts and response summaries

### Original assessment planning prompt

**User prompt:** “I’m completing the attached course waitlist assessment. Inspect the current project structure and pom.xml. Do not edit or create files yet. The project should implement only one course offering: enrollment, dropping, prerequisite checks, and FIFO waitlist promotion. No frontend, database, deployment, or unrelated features.

First, summarize the generated project setup and any dependency or Java-version concerns. Then propose a minimal implementation plan and a clear policy for what happens when an ineligible learner reaches the front of the waitlist. Keep it concise. Wait for my approval before making changes.”

**Codex response summary:** “Codex identified a small Spring Boot starter using Java 21, Spring MVC, and validation. It proposed an in-memory course offering with REST endpoints and FIFO promotion. It recommended removing ineligible waiters and continuing through the queue. It could not reliably read the PDF or verify the Maven wrapper in that turn.”

### Revised planning prompt

**User prompt:** “Revise the plan before implementation:
- Apply prerequisite checks before both enrollment and waitlist entry. Recheck eligibility during promotion; remove an ineligible learner and continue FIFO.
- Define how the request represents prerequisite completion and document the default prerequisite rule. Don’t invent course-specific facts.
- Keep the required scope to enrollment, dropping an enrolled learner, and FIFO promotion. Don’t add waitlist cancellation unless needed for a clear acceptance criterion.
- Include tests for available/full capacity, duplicate requests, FIFO promotion, prerequisite failure, invalid requests, and invalid or repeated drops.
- Record this prompt and the relevant AI suggestions in AI-USE.md; leave decision and verification fields for me to complete after reviewing the changes.
- Use the assessment requirements provided in this chat. Don’t state that they are unverified.
Return the revised plan only. Don’t edit files yet.”

**Codex revised-plan summary:** The revised plan proposed an empty default prerequisite list, checks before enrollment and waitlist entry, FIFO promotion with eligibility rechecks and removal of ineligible learners, atomic state changes, and focused tests.

### Initial plan approval and feature implementation

**User prompt:** “Yes, this plan looks good. Implement this.”

**Codex response summary:** The approved plan text was not visible in that turn, so Codex inspected the project and asked the user to provide the missing plan details.

**Implementation clarification prompt (verbatim):** “The approved plan is to build the course waitlist feature, not just change pom.xml. Please inspect the whole project and implement it now. Add one in-memory course offering with a small REST API to view status, enroll, and drop an enrolled learner. Check prerequisites before enrollment and waitlisting. When a seat opens, promote the first eligible learner in FIFO order; remove ineligible learners and keep checking the queue. Make state changes thread-safe. Add focused tests for capacity, duplicates, prerequisites, FIFO promotion, invalid requests, and invalid or repeated drops. Create DESIGN.md, README.md, LIMITATIONS.md, and AI-USE.md. In the AI-use log, record prompts and suggestions accurately, and leave my decisions and review notes for me to fill in. Keep the existing Java and Spring setup unless a change is needed. No database, frontend, or waitlist cancellation. Run the tests and give me a short summary of files changed and results.”

**Codex response summary:** Implemented the in-memory service, REST endpoints, tests, and requested documents. The first pass used specific course and prerequisite identifiers as demo defaults; the user later requested generic values instead. The first test run passed 7 tests after correcting a Spring Boot 4 test import.

### Assessment alignment corrections

**User prompt:** Use clearly labeled generic demo values, leave required prerequisites empty by default, test prerequisite failure with an open seat and waitlist behavior, keep any ineligible-waiter test setup internal, and update the AI-use log without claiming unreviewed suggestions were accepted.

**Codex response summary:** Changed the offering to generic demo metadata with an empty prerequisite set. Added prerequisite tests and an ineligible-promotion test using test-only setup. Updated the docs and recorded 10 passing tests (9 service tests, 1 API test).

### API happy-path test

**User prompt:** “Add one API test for the successful flow: enroll two learners, waitlist a third, drop one enrolled learner, then check that the waitlisted learner was promoted. Use unique learner IDs and the demo offering’s empty prerequisite list. Keep production code unchanged unless the test reveals a real issue. Run the tests and update AI-USE.md with this prompt, the relevant suggestion, and the test result. Leave my review notes pending.”

**Codex response summary:** Added an HTTP-level enrollment, waitlist, drop, and promotion test using unique IDs. Production code was unchanged. The suite passed 11 tests (9 service tests, 2 API tests).

### Final assessment updates

**User prompt:** Strengthen tests so duplicate requests, malformed requests, invalid drops, and repeated drops leave state unchanged; document capacity, uniqueness, and FIFO invariants; add a complete README demo; record planning prompts, response summaries, and each suggestion’s disposition; leave personal review notes pending; and run `./mvnw -q test`.

**Codex response summary:** Added unchanged-state assertions for rejected service operations and malformed API requests; documented the three invariants and full API demo; organized this log around prompts, response summaries, suggestion dispositions, and verification. Test result is recorded below after running the requested command.

### IntelliJ HTTP Client demo

**User prompt:** “Create course-api.http in the project root with IntelliJ HTTP Client requests for viewing the course, enrolling two learners, waitlisting a third, dropping the first learner, and verifying promotion. Use DEMO-COURSE and empty prerequisites. Add this prompt and a short summary to AI-USE.md. Leave production code unchanged.”

**Codex response summary:** Added `course-api.http` with the requested request sequence, using `DEMO-COURSE` and empty prerequisite arrays. Production code was unchanged.

### Postman collection

**User prompt:** “Add a Postman collection for this project that demonstrates enrollment, waitlisting, dropping, FIFO promotion, duplicate rejection, and prerequisite rejection. Include response checks for the expected status codes. Separate the default demo from the prerequisite-demo profile demo. Update the README with Postman import steps and the command to start the profile. Record this work in AI-USE.md. Keep production code unchanged.”

**Codex response summary:** Added a Postman collection with separate default and prerequisite-demo folders, ordered requests, and response checks for the expected status codes and final FIFO state. Added import and startup instructions to the README. Production code was unchanged.

### Optional prerequisite demo profile

**User prompt:** “Add a simple optional Spring profile called prerequisite-demo that requires PREREQUISITE-1 for the demo course. Keep the default offering’s prerequisites empty.

Add IntelliJ HTTP Client requests showing a learner rejected with 422 and another learner successfully enrolled after completing the prerequisite.

Update the README with how to activate the profile in IntelliJ. Keep the existing enrollment and FIFO rules unchanged. Avoid building a policy engine.

Run the tests and record this change and its verification in AI-USE.md.”

**Codex response summary:** Added a profile-specific prerequisite property while leaving the default prerequisite list empty, added HTTP examples and IntelliJ activation instructions, and added an API test for rejection without the prerequisite and successful enrollment with it. Existing enrollment and FIFO behavior was left unchanged; test verification is recorded below.

## Useful Codex suggestions and disposition

| Suggestion | User disposition | Related files or decision |
| --- | --- | --- |
| Preserve the existing Java, Spring Boot, Maven, and validation setup. | **Accepted**; the user requested keeping the existing setup. | `pom.xml` remains unchanged. |
| Use one in-memory offering and protect state changes and snapshots with a single lock. | **Accepted** at the requirement level: one in-memory offering and thread-safe state changes. The specific single-lock implementation remains a code-review detail. | `CourseOfferingService.java`; user-approved requirements. |
| Keep enrolled learners in insertion order and the waitlist FIFO; skip ineligible entries and continue scanning. | **Accepted**; the user explicitly approved FIFO promotion and continuing after removing ineligible waiters. | `CourseOfferingService.java`, `DESIGN.md`, service tests. |
| Use explicit HTTP codes for malformed input, unknown resources, duplicate enrollment, and missing prerequisites. | **Accepted** based on the user's review notes: 400 for malformed requests, 404 for unknown courses or learners who aren’t enrolled, 409 for duplicate requests, and 422 when prerequisites are missing. | `ApiExceptionHandler.java`, `EnrollmentException.java`; user review notes below. |
| Use specific course and prerequisite identifiers as demo data. | **Edited** per user direction to avoid inventing assessment facts: the offering now has generic demo labels and no required prerequisites by default. | `CourseOfferingService.java`, `README.md`, `DESIGN.md`, `LIMITATIONS.md`. |
| Use a package-private constructor to configure test prerequisites, and insert an ineligible waitlist entry by reflection in the test. | **Edited** per user direction: the package-private constructor configures prerequisites for tests; reflection inserts the ineligible waitlist entry only in the test. The reflection setup is test-only and adds no public API. | `CourseOfferingService.java`, `CourseOfferingServiceTests.java`; no public API added. |
| Test the complete HTTP enrollment, waitlist, drop, and promotion flow with unique learner IDs. | **Accepted**; the user directly requested this test. | `CourseOfferingApiTests.java`. |
| Assert rejected duplicate, malformed, invalid-drop, and repeated-drop operations leave state unchanged. | **Accepted**; the user directly requested this verification. | `CourseOfferingServiceTests.java`, `CourseOfferingApiTests.java`. |
| Add prerequisite requirements through one small optional Spring profile and verify both rejected and successful enrollment requests. | **Accepted**; directly requested by the user, with the empty prerequisite default preserved. | `application-prerequisite-demo.properties`, `CourseOfferingService.java`, `PrerequisiteDemoApiTests.java`, `course-api.http`, `README.md`. |
| Provide runnable Postman examples with status checks, separated by default and prerequisite-demo configuration. | **Accepted**; directly requested by the user. | `course-registration.postman_collection.json`, `README.md`; production behavior unchanged. |

## Verification

`./mvnw -q test` passed: 12 tests total (9 service tests and 3 API tests, including the prerequisite-demo profile test), with 0 failures and 0 errors.

## Personal review notes

- I ran ./mvnw -q test locally with Java 21.0.13. The command completed without test failures. Maven’s quiet mode did not show the test count.
- I reviewed CourseOfferingService and CourseOfferingController. I understand how the service checks capacity and duplicates, checks prerequisites, and promotes eligible learners in FIFO order after a drop.
- I reviewed the tests for unchanged state after rejected requests and the HTTP flow for enrollment, waitlisting, dropping, and promotion.
- The ineligible-waiter test uses reflection to create a queue state that normal API requests cannot create. I understand it tests the defensive promotion rule, and that this setup is test-only.
- I reviewed the documented limitations: state is in memory and is lost on restart; prerequisite completion is supplied by the caller and is not externally verified.
- I reviewed the HTTP error responses and accept them: 400 for malformed requests, 404 for unknown courses or learners who aren’t enrolled, 409 for duplicate requests, and 422 when prerequisites are missing.
