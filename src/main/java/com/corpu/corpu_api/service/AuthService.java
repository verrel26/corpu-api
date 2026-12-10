package com.corpu.corpu_api.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.corpu.corpu_api.dto.LoginRequest;
import com.corpu.corpu_api.dto.LoginResponse;
import com.corpu.corpu_api.entity.AuditLog;
import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.repository.AuditLogRepository;
import com.corpu.corpu_api.repository.EmployeeRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final EmployeeRepository employeeRepository;
    private final AuditLogRepository auditLogRepository;
    private final RedisSessionService redisSessionService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(EmployeeRepository employeeRepository,
            AuditLogRepository auditLogRepository,
            RedisSessionService redisSessionService) {
        this.employeeRepository = employeeRepository;
        this.auditLogRepository = auditLogRepository;
        this.redisSessionService = redisSessionService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        Employee employee = employeeRepository.findByNip(request.nip()).orElse(null);

        if (employee == null ||
                !encoder.matches(request.password(), employee.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "NIP atau password salah");
        }

        redisSessionService.register(employee.getNip());

        AuditLog log = new AuditLog();
        log.setEntityName("Auth");
        log.setEntityId(employee.getNip());
        log.setAction("LOGIN_SUCCESS");
        log.setPerformedBy(employee.getNip());
        log.setOldValue("-");
        log.setNewValue("Sesi aktif 15 menit, sessionId=" + UUID.randomUUID());
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);

        return new LoginResponse(
                employee.getNip(),
                employee.getName(),
                employee.getRole(),
                UUID.randomUUID().toString());
    }
}
