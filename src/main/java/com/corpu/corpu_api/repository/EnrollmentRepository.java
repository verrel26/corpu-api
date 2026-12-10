package com.corpu.corpu_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.corpu.corpu_api.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByEmployeeNip(String nip);

    List<Enrollment> findByEmployeeNipAndCourseCode(String nip, String courseCode);
}
