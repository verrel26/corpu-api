package com.corpu.corpu_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.corpu.corpu_api.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCode(String code);
}