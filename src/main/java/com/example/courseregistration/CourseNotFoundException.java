package com.example.courseregistration;

public class CourseNotFoundException extends RuntimeException {
    public CourseNotFoundException(String courseId) {
        super("Course offering not found: " + courseId);
    }
}
