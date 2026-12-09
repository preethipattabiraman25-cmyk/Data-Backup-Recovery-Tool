
package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.BackupHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BackupHistoryRepository
        extends JpaRepository<BackupHistory, Long> {

    List<BackupHistory> findAllByOrderByCreatedAtDesc();
}
