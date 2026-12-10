package com.corpu.corpu_api.config;

import java.util.List;

import com.corpu.corpu_api.entity.Course;
import com.corpu.corpu_api.entity.Employee;
import com.corpu.corpu_api.enums.Role;
import com.corpu.corpu_api.repository.CourseRepository;
import com.corpu.corpu_api.repository.EmployeeRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataSeeder(EmployeeRepository employeeRepository, CourseRepository courseRepository) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (employeeRepository.count() > 0) {
            return;
        }
        seedEmployees();
        seedMandatoryCourse();
    }

    private void seedEmployees() {
        List<Employee> employees = List.of(
                new Employee(
                        "EMP001",
                        "Verrel Prawira",
                        "verrelprawira@gmail.com",
                        "Operations",
                        encoder.encode("Password123!"),
                        Role.EMPLOYEE),
                new Employee(
                        "EMP002",
                        "Haikal Santoso",
                        "haikal@bank.co.id",
                        "IT",
                        encoder.encode("Password123!"),
                        Role.EMPLOYEE),
                new Employee(
                        "ADM001",
                        "Angga Ainal Haq",
                        "anggaainal@bank.co.id",
                        "Learning & Development",
                        encoder.encode("Admin@123"),
                        Role.LEARNING_ADMIN));

        employeeRepository.saveAll(employees);
    }

    private void seedMandatoryCourse() {
        courseRepository.save(new Course(
                null,
                "APU-PPT-2026",
                "Anti-Money Laundering (APU-PPT) 2026",
                true,
                80,
                12));
    }

}
