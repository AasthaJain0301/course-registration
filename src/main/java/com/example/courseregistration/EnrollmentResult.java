package com.example.courseregistration;

public record EnrollmentResult(String learnerId, EnrollmentStatus status) {
    public enum EnrollmentStatus {
        ENROLLED,
        WAITLISTED
    }
}
