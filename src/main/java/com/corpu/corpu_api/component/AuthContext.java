package com.corpu.corpu_api.component;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.enums.Role;
import com.corpu.corpu_api.repository.EmployeeRepository;

@Component
public class AuthContext {
    private final EmployeeRepository repo;

    public AuthContext(EmployeeRepository repo) {
        this.repo = repo;
    }

    public Employee requireUser(String nipHeader) {
        if (nipHeader == null || nipHeader.isBlank())
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Header X-User Nip wajib di isi ");
        return repo.findByNip(nipHeader)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User tidak di temukan"));
    }

    public void requireAdmin(Employee user) {
        if (user.getRole() != Role.LEARNING_ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akses khusus LEARNING ADMIN");
    }

}
