package com.lms.enrollmentservice.controller;

import com.lms.enrollmentservice.dto.EnrollmentDto;
import com.lms.enrollmentservice.model.Enrollment;
import com.lms.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<Enrollment> createEnrollment(@Valid @RequestBody EnrollmentDto dto) {
        return ResponseEntity.ok(enrollmentService.createEnrollment(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollmentById(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id));
    }

    @GetMapping
    public ResponseEntity<List<Enrollment>> getEnrollments(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return ResponseEntity.ok(enrollmentService.getEnrollmentsByUserId(userId));
        }
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }
}
