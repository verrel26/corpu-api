package com.corpu.corpu_api.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.corpu.corpu_api.dto.EnrollmentRequest;
import com.corpu.corpu_api.dto.EnrollmentResponse;
import com.corpu.corpu_api.entity.AuditLog;
import com.corpu.corpu_api.entity.Course;
import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.entity.Enrollment;
import com.corpu.corpu_api.enums.EnrollmentStatus;
import com.corpu.corpu_api.enums.Role;
import com.corpu.corpu_api.repository.AuditLogRepository;
import com.corpu.corpu_api.repository.CourseRepository;
import com.corpu.corpu_api.repository.EmployeeRepository;
import com.corpu.corpu_api.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final AuditLogRepository auditLogRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            AuditLogRepository auditLogRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public EnrollmentResponse createEnrollment(EnrollmentRequest req, Employee admin) {
        Employee emp = employeeRepository.findByNip(req.employeeNip())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "employeeNip tidak ditemukan"));
        Course course = courseRepository.findByCode(req.courseCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "courseCode tidak ditemukan"));

        boolean activeExists = enrollmentRepository
                .findByEmployeeNipAndCourseCode(req.employeeNip(), req.courseCode()).stream()
                .anyMatch(e -> e.getStatus() == EnrollmentStatus.ASSIGNED
                        || e.getStatus() == EnrollmentStatus.IN_PROGRESS);
        if (activeExists)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment aktif untuk kursus ini sudah ada");

        Enrollment enr = enrollmentRepository.save(new Enrollment(emp, course, EnrollmentStatus.ASSIGNED));
        audit("Enrollment", String.valueOf(enr.getId()), "ENROLL_CREATED", admin.getNip(), "-", "ASSIGNED");
        return toResponse(enr);
    }

    @Transactional
    public EnrollmentResponse submitScore(Long id, Integer score, Employee user) {
        Enrollment enr = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment tidak ditemukan"));

        if (!enr.getEmployee().getNip().equals(user.getNip()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hanya pemilik enrollment yang boleh submit nilai");

        if (enr.getStatus() == EnrollmentStatus.COMPLETED || enr.getStatus() == EnrollmentStatus.EXPIRED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment sudah selesai/kedaluwarsa");

        String oldValue = enr.getStatus().name() + " (score=" + enr.getScore() + ")";

        if (score >= enr.getCourse().getPassingScore()) {
            LocalDateTime now = LocalDateTime.now();
            enr.setStatus(EnrollmentStatus.COMPLETED);
            enr.setScore(score);
            enr.setCompletedAt(now);
            enr.setExpiredAt(now.plusMonths(enr.getCourse().getValidityMonths()));
        } else {
            enr.setStatus(EnrollmentStatus.IN_PROGRESS);
            enr.setScore(score);
        }
        enrollmentRepository.save(enr);

        audit("Enrollment", String.valueOf(enr.getId()), "SCORE_SUBMITTED", user.getNip(),
                oldValue, enr.getStatus().name() + " (score=" + score + ")");

        return toResponse(enr);
    }

    public Map<String, Object> complianceSummary(String nipTarget, Employee user) {
        boolean isAdmin = user.getRole() == Role.LEARNING_ADMIN;
        if (!isAdmin && !user.getNip().equals(nipTarget))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Boleh melihat ringkasan milik sendiri atau sebagai admin");

        employeeRepository.findByNip(nipTarget)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Karyawan tidak ditemukan"));

        List<Map<String, Object>> items = new ArrayList<>();
        boolean allCompliant = true;
        boolean hasMandatory = false;

        for (Enrollment e : enrollmentRepository.findByEmployeeNip(nipTarget)) {
            if (!Boolean.TRUE.equals(e.getCourse().getIsMandatory()))
                continue;
            hasMandatory = true;

            EnrollmentStatus display = e.getStatus();
            if (display == EnrollmentStatus.COMPLETED
                    && e.getExpiredAt() != null
                    && e.getExpiredAt().isBefore(LocalDateTime.now())) {
                display = EnrollmentStatus.EXPIRED;
            }
            if (display != EnrollmentStatus.COMPLETED)
                allCompliant = false;

            items.add(Map.of(
                    "courseCode", e.getCourse().getCode(),
                    "courseTitle", e.getCourse().getTitle(),
                    "status", display.name(),
                    "score", e.getScore() == null ? "-" : e.getScore(),
                    "completedAt", e.getCompletedAt() == null ? "-" : e.getCompletedAt().toString(),
                    "expiredAt", e.getExpiredAt() == null ? "-" : e.getExpiredAt().toString()));
        }

        return Map.of(
                "nip", nipTarget,
                "overallStatus", (hasMandatory && allCompliant) ? "COMPLIANT" : "NON_COMPLIANT",
                "mandatoryTrainings", items);
    }

    private void audit(String entity, String id, String action, String by, String oldV, String newV) {
        AuditLog log = new AuditLog();
        log.setEntityName(entity);
        log.setEntityId(id);
        log.setAction(action);
        log.setPerformedBy(by);
        log.setOldValue(oldV);
        log.setNewValue(newV);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return new EnrollmentResponse(e.getId(), e.getEmployee().getNip(), e.getEmployee().getName(),
                e.getCourse().getCode(), e.getCourse().getTitle(), e.getStatus(),
                e.getScore(), e.getCompletedAt(), e.getExpiredAt());
    }
}