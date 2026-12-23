package com.example.courseregistration;

import java.util.List;
import java.util.Set;

public record CourseOffering(
        String courseId,
        String title,
        int capacity,
        Set<String> prerequisites,
        List<String> enrolledLearners,
        List<String> waitlistedLearners) {
}
