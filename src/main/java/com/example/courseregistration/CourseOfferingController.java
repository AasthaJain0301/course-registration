package com.example.courseregistration;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseOfferingController {
    private final CourseOfferingService service;

    public CourseOfferingController(CourseOfferingService service) {
        this.service = service;
    }

    @GetMapping("/{courseId}")
    public CourseOffering status(@PathVariable String courseId) {
        return service.getOffering(courseId);
    }

    @PostMapping("/{courseId}/enroll")
    @ResponseStatus(HttpStatus.OK)
    public EnrollmentResult enroll(@PathVariable String courseId, @Valid @RequestBody EnrollmentRequest request) {
        return service.enroll(courseId, request);
    }

    @DeleteMapping("/{courseId}/enrollments/{learnerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void drop(@PathVariable String courseId, @PathVariable String learnerId) {
        service.drop(courseId, learnerId);
    }
}
