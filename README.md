# Course registration waitlist

This Spring Boot application demonstrates one in-memory course offering with enrollment, prerequisite checking, and FIFO waitlist promotion. Its generic demo offering uses ID `DEMO-COURSE`, title `Demo course offering`, capacity two, and an empty prerequisite list. These values are illustrative defaults, not assessment-provided facts.

## Run

Requires Java 21. Run the tests with `./mvnw -q test`, then start the application with `./mvnw spring-boot:run`.

## Optional prerequisite demo profile

The default offering has no required prerequisites. To enable the demo prerequisite, open **Run → Edit Configurations** in IntelliJ, select the `CourseRegistrationApplication` Spring Boot run configuration, enter `prerequisite-demo` in **Active profiles**, and run or restart the application. This profile requires learners to report completion of `PREREQUISITE-1`; enrollment without it returns `422`.

The `course-api.http` file includes requests for both the rejected enrollment and a successful enrollment with the prerequisite completed. Run those requests while the `prerequisite-demo` profile is active.

## Postman collection

Import `course-registration.postman_collection.json` in Postman using **Import → File**. It contains separate folders for the default demo and the `prerequisite-demo` profile. In each folder, run the requests in order; response tests check the expected status codes and the default folder checks the final FIFO promotion state. Restart the application before rerunning a folder because offering state is in memory.

Start the default demo with `./mvnw spring-boot:run`. Start the prerequisite demo with `./mvnw spring-boot:run -Dspring-boot.run.profiles=prerequisite-demo` before running its Postman folder.

## Complete enrollment and promotion demo

The demo offering has two seats and no required prerequisites. First, enroll two learners:

```sh
curl -X POST http://localhost:8080/api/courses/DEMO-COURSE/enroll \
  -H 'Content-Type: application/json' \
  -d '{"learnerId":"learner-1","completedPrerequisites":[]}'

curl -X POST http://localhost:8080/api/courses/DEMO-COURSE/enroll \
  -H 'Content-Type: application/json' \
  -d '{"learnerId":"learner-2","completedPrerequisites":[]}'
```

The third learner joins the waitlist because both seats are occupied:

```sh
curl -X POST http://localhost:8080/api/courses/DEMO-COURSE/enroll \
  -H 'Content-Type: application/json' \
  -d '{"learnerId":"learner-3","completedPrerequisites":[]}'
```

Drop the first learner. The waitlisted learner is promoted automatically. View the final state to confirm learner-2 and learner-3 are enrolled and the waitlist is empty:

```sh
curl -X DELETE http://localhost:8080/api/courses/DEMO-COURSE/enrollments/learner-1
curl http://localhost:8080/api/courses/DEMO-COURSE
```

See [DESIGN.md](DESIGN.md) for the API and state model, and [LIMITATIONS.md](LIMITATIONS.md) for prototype constraints.
