package com.example.courseregistration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourseOfferingServiceTests {
    private static final String COURSE_ID = CourseOfferingService.COURSE_ID;
    private static final Set<String> REQUIRED = Set.of("PREREQUISITE-1");
    private CourseOfferingService service;

    @BeforeEach
    void setUp() {
        service = new CourseOfferingService(COURSE_ID, "Test offering", 2, Set.of());
    }

    @Test
    void defaultOfferingUsesGenericDemoMetadataAndNoPrerequisites() {
        CourseOffering offering = new CourseOfferingService().getOffering(COURSE_ID);

        assertEquals("Demo course offering", offering.title());
        assertEquals(Set.of(), offering.prerequisites());
        assertEquals(2, offering.capacity());
    }

    @Test
    void enforcesCapacityAndQueuesAdditionalLearners() {
        assertEquals(EnrollmentResult.EnrollmentStatus.ENROLLED, service.enroll(COURSE_ID, request("A")).status());
        assertEquals(EnrollmentResult.EnrollmentStatus.ENROLLED, service.enroll(COURSE_ID, request("B")).status());
        assertEquals(EnrollmentResult.EnrollmentStatus.WAITLISTED, service.enroll(COURSE_ID, request("C")).status());
        assertEquals(2, service.getOffering(COURSE_ID).enrolledLearners().size());
        assertEquals(List.of("C"), service.getOffering(COURSE_ID).waitlistedLearners());
    }

    @Test
    void rejectsDuplicateEnrollmentAndWaitlisting() {
        service.enroll(COURSE_ID, request("A"));
        CourseOffering beforeDuplicateEnrollment = service.getOffering(COURSE_ID);
        assertEquals(409, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, request("A"))).status());
        assertEquals(beforeDuplicateEnrollment, service.getOffering(COURSE_ID));

        service.enroll(COURSE_ID, request("B"));
        service.enroll(COURSE_ID, request("C"));
        CourseOffering beforeDuplicateWaitlistRequest = service.getOffering(COURSE_ID);
        assertEquals(409, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, request("C"))).status());
        assertEquals(beforeDuplicateWaitlistRequest, service.getOffering(COURSE_ID));
    }

    @Test
    void rejectsMissingPrerequisiteWhileASeatIsOpen() {
        service = serviceWithRequiredPrerequisites();

        assertEquals(422, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, new EnrollmentRequest("A", Set.of()))).status());
        assertEquals(List.of(), service.getOffering(COURSE_ID).enrolledLearners());
        assertEquals(List.of(), service.getOffering(COURSE_ID).waitlistedLearners());
    }

    @Test
    void checksPrerequisitesBeforeWaitlistingWhenOfferingIsFull() {
        service = serviceWithRequiredPrerequisites();
        service.enroll(COURSE_ID, request("A"));
        service.enroll(COURSE_ID, request("B"));

        assertEquals(422, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, new EnrollmentRequest("C", Set.of()))).status());
        assertEquals(List.of(), service.getOffering(COURSE_ID).waitlistedLearners());
    }

    @Test
    void promotesWaitlistedLearnersInFifoOrder() {
        service.enroll(COURSE_ID, request("A"));
        service.enroll(COURSE_ID, request("B"));
        service.enroll(COURSE_ID, request("C"));
        service.enroll(COURSE_ID, request("D"));
        service.drop(COURSE_ID, "A");
        assertEquals(List.of("B", "C"), service.getOffering(COURSE_ID).enrolledLearners());
        service.drop(COURSE_ID, "B");
        assertEquals(List.of("C", "D"), service.getOffering(COURSE_ID).enrolledLearners());
    }

    @Test
    void removesAnIneligibleWaiterAndPromotesTheNextEligibleLearner() throws Exception {
        service = serviceWithRequiredPrerequisites();
        service.enroll(COURSE_ID, request("A"));
        service.enroll(COURSE_ID, request("B"));
        addWaitlistEntry(service, "ineligible", Set.of());
        addWaitlistEntry(service, "eligible", REQUIRED);

        service.drop(COURSE_ID, "A");

        assertEquals(List.of("B", "eligible"), service.getOffering(COURSE_ID).enrolledLearners());
        assertEquals(List.of(), service.getOffering(COURSE_ID).waitlistedLearners());
    }

    @Test
    void rejectsInvalidAndRepeatedDrops() {
        service.enroll(COURSE_ID, request("A"));
        service.enroll(COURSE_ID, request("B"));
        service.enroll(COURSE_ID, request("C"));
        CourseOffering initialState = service.getOffering(COURSE_ID);
        assertEquals(400, assertThrows(EnrollmentException.class,
                () -> service.drop(COURSE_ID, " ")).status());
        assertEquals(initialState, service.getOffering(COURSE_ID));
        assertEquals(404, assertThrows(EnrollmentException.class,
                () -> service.drop(COURSE_ID, "missing")).status());
        assertEquals(initialState, service.getOffering(COURSE_ID));

        service.drop(COURSE_ID, "A");
        CourseOffering stateAfterFirstDrop = service.getOffering(COURSE_ID);
        assertEquals(404, assertThrows(EnrollmentException.class,
                () -> service.drop(COURSE_ID, "A")).status());
        assertEquals(stateAfterFirstDrop, service.getOffering(COURSE_ID));
    }

    @Test
    void rejectsUnknownOfferingAndMalformedEnrollment() {
        assertThrows(CourseNotFoundException.class, () -> service.getOffering("unknown"));
        service.enroll(COURSE_ID, request("A"));
        service.enroll(COURSE_ID, request("B"));
        service.enroll(COURSE_ID, request("C"));
        CourseOffering initialState = service.getOffering(COURSE_ID);
        assertEquals(400, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, new EnrollmentRequest(" ", Set.of()))).status());
        assertEquals(initialState, service.getOffering(COURSE_ID));
        assertEquals(400, assertThrows(EnrollmentException.class,
                () -> service.enroll(COURSE_ID, new EnrollmentRequest("A", null))).status());
        assertEquals(initialState, service.getOffering(COURSE_ID));
    }

    private CourseOfferingService serviceWithRequiredPrerequisites() {
        return new CourseOfferingService(COURSE_ID, "Test offering", 2, REQUIRED);
    }

    private EnrollmentRequest request(String learnerId) {
        return new EnrollmentRequest(learnerId, REQUIRED);
    }

    @SuppressWarnings("unchecked")
    private void addWaitlistEntry(CourseOfferingService target, String learnerId, Set<String> completed)
            throws Exception {
        Field waitlistField = CourseOfferingService.class.getDeclaredField("waitlist");
        waitlistField.setAccessible(true);
        Deque<Object> queue = (ArrayDeque<Object>) waitlistField.get(target);

        Class<?> entryType = CourseOfferingService.class.getDeclaredClasses()[0];
        Constructor<?> constructor = entryType.getDeclaredConstructor(String.class, Set.class);
        constructor.setAccessible(true);
        queue.addLast(constructor.newInstance(learnerId, completed));
    }
}
