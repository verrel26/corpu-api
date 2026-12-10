package com.corpu.corpu_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.corpu.corpu_api.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByNip(String nip);

}
