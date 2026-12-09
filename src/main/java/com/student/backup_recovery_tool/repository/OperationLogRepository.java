package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OperationLogRepository
        extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findAllByOrderByCreatedAtDesc();
}