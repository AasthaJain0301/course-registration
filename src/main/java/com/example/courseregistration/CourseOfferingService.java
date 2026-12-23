package com.example.courseregistration;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CourseOfferingService {
    public static final String COURSE_ID = "DEMO-COURSE";
    private static final String COURSE_TITLE = "Demo course offering";
    private static final int DEFAULT_CAPACITY = 2;

    private final String courseId;
    private final String courseTitle;
    private final int capacity;
    private final Set<String> prerequisites;
    private final Object lock = new Object();
    private final LinkedHashMap<String, Set<String>> enrolled = new LinkedHashMap<>();
    private final ArrayDeque<WaitlistEntry> waitlist = new ArrayDeque<>();

    @Autowired
    public CourseOfferingService(@Value("${course.offering.prerequisites:}") String configuredPrerequisites) {
        this(COURSE_ID, COURSE_TITLE, DEFAULT_CAPACITY, parsePrerequisites(configuredPrerequisites));
    }

    CourseOfferingService() {
        this(COURSE_ID, COURSE_TITLE, DEFAULT_CAPACITY, Set.of());
    }

    CourseOfferingService(String courseId, String courseTitle, int capacity, Set<String> prerequisites) {
        if (courseId == null || courseId.isBlank() || courseTitle == null || courseTitle.isBlank() || capacity < 1) {
            throw new IllegalArgumentException("Course identity and positive capacity are required");
        }
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.capacity = capacity;
        this.prerequisites = Set.copyOf(prerequisites);
    }

    private static Set<String> parsePrerequisites(String configuredPrerequisites) {
        if (configuredPrerequisites == null || configuredPrerequisites.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(configuredPrerequisites.split(","))
                .map(String::trim)
                .filter(prerequisite -> !prerequisite.isEmpty())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    public CourseOffering getOffering(String courseId) {
        synchronized (lock) {
            verifyCourse(courseId);
            return snapshot();
        }
    }

    public EnrollmentResult enroll(String courseId, EnrollmentRequest request) {
        synchronized (lock) {
            verifyCourse(courseId);
            if (request == null || request.learnerId() == null || request.learnerId().isBlank()
                    || request.completedPrerequisites() == null) {
                throw new EnrollmentException(400, "learnerId and completedPrerequisites are required");
            }
            String learnerId = request.learnerId().trim();
            if (enrolled.containsKey(learnerId) || waitlist.stream().anyMatch(e -> e.learnerId().equals(learnerId))) {
                throw new EnrollmentException(409, "Learner is already enrolled or waitlisted");
            }
            Set<String> completions = Set.copyOf(request.completedPrerequisites());
            if (!completions.containsAll(prerequisites)) {
                throw new EnrollmentException(422, "Learner has not completed all course prerequisites");
            }
            if (enrolled.size() < capacity) {
                enrolled.put(learnerId, completions);
                return new EnrollmentResult(learnerId, EnrollmentResult.EnrollmentStatus.ENROLLED);
            }
            waitlist.addLast(new WaitlistEntry(learnerId, completions));
            return new EnrollmentResult(learnerId, EnrollmentResult.EnrollmentStatus.WAITLISTED);
        }
    }

    public void drop(String courseId, String learnerId) {
        synchronized (lock) {
            verifyCourse(courseId);
            if (learnerId == null || learnerId.isBlank()) {
                throw new EnrollmentException(400, "learnerId is required");
            }
            if (!enrolled.containsKey(learnerId)) {
                throw new EnrollmentException(404, "Learner is not enrolled in this course");
            }
            enrolled.remove(learnerId);
            promoteEligibleWaitlistEntries();
        }
    }

    private void promoteEligibleWaitlistEntries() {
        while (enrolled.size() < capacity && !waitlist.isEmpty()) {
            WaitlistEntry candidate = waitlist.removeFirst();
            if (candidate.completedPrerequisites().containsAll(prerequisites)) {
                enrolled.put(candidate.learnerId(), candidate.completedPrerequisites());
            }
        }
    }

    private CourseOffering snapshot() {
        return new CourseOffering(courseId, courseTitle, capacity,
                prerequisites, List.copyOf(enrolled.keySet()), waitlist.stream().map(WaitlistEntry::learnerId).toList());
    }

    private void verifyCourse(String courseId) {
        if (!this.courseId.equals(courseId)) {
            throw new CourseNotFoundException(courseId);
        }
    }

    private record WaitlistEntry(String learnerId, Set<String> completedPrerequisites) {
    }
}
