package com.corpu.corpu_api.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corpu.corpu_api.component.AuthContext;
import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.entity.Enrollment;
import com.corpu.corpu_api.enums.EnrollmentStatus;
import com.corpu.corpu_api.enums.Role;
import com.corpu.corpu_api.repository.EnrollmentRepository;
import com.corpu.corpu_api.service.RedisSessionService;

@RestController
@RequestMapping("/api")
public class HomeController {

    private final AuthContext authContext;
    private final EnrollmentRepository enrollmentRepository;
    private final RedisSessionService redisSessionService;

    public HomeController(AuthContext authContext, EnrollmentRepository enrollmentRepository,
            RedisSessionService redisSessionService) {
        this.authContext = authContext;
        this.enrollmentRepository = enrollmentRepository;
        this.redisSessionService = redisSessionService;
    }

    @GetMapping("/home")
    public Map<String, Object> home(@RequestHeader(value = "X-User-Nip", required = false) String nip) {
        Employee user = authContext.requireUser(nip);

        List<Enrollment> enrollments = enrollmentRepository.findByEmployeeNip(user.getNip());

        long completed = enrollments.stream().filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED).count();
        long inProgress = enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.IN_PROGRESS).count();
        long assigned = enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ASSIGNED).count();
        long expired = enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.EXPIRED).count();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("greeting", "Halo, " + user.getName());
        response.put("role", user.getRole().name());
        response.put("mandatorySummary", Map.of(
                "total", enrollments.size(),
                "completed", completed,
                "inProgress", inProgress,
                "assigned", assigned,
                "expired", expired));

        if (user.getRole() == Role.LEARNING_ADMIN) {
            response.put("activeUsers", redisSessionService.countActive());
        }
        return response;
    }

}
