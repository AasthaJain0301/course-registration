package com.example.courseregistration;

public class EnrollmentException extends RuntimeException {
    private final int status;

    public EnrollmentException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
