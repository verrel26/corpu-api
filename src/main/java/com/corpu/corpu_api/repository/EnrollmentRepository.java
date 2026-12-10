package com.corpu.corpu_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.corpu.corpu_api.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

}
