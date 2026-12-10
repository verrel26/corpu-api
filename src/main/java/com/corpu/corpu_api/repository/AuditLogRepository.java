package com.corpu.corpu_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.corpu.corpu_api.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

}
