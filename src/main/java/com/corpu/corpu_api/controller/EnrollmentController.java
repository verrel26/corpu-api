package com.corpu.corpu_api.controller;

import java.util.Map;

import com.corpu.corpu_api.component.AuthContext;
import com.corpu.corpu_api.dto.EnrollmentRequest;
import com.corpu.corpu_api.dto.EnrollmentResponse;
import com.corpu.corpu_api.dto.ScoreRequest;
import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final AuthContext authContext;

    public EnrollmentController(EnrollmentService enrollmentService, AuthContext authContext) {
        this.enrollmentService = enrollmentService;
        this.authContext = authContext;
    }

    @PostMapping("/enrollments")
    public EnrollmentResponse create(
            @RequestHeader(value = "X-User-Nip", required = false) String nip,
            @Valid @RequestBody EnrollmentRequest req) {
        Employee admin = authContext.requireUser(nip);
        authContext.requireAdmin(admin);
        return enrollmentService.createEnrollment(req, admin);
    }

    @PostMapping("/enrollments/{id}/submit-score")
    public EnrollmentResponse submit(
            @RequestHeader(value = "X-User-Nip", required = false) String nip,
            @PathVariable Long id,
            @Valid @RequestBody ScoreRequest req) {
        Employee user = authContext.requireUser(nip);
        return enrollmentService.submitScore(id, req.score(), user);
    }

    @GetMapping("/employees/{nip}/compliance-summary")
    public Map<String, Object> compliance(
            @RequestHeader(value = "X-User-Nip", required = false) String nipHeader,
            @PathVariable String nip) {
        Employee user = authContext.requireUser(nipHeader);
        return enrollmentService.complianceSummary(nip, user);
    }
}