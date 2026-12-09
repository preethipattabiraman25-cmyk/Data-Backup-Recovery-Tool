
package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.RecoveryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecoveryHistoryRepository
        extends JpaRepository<RecoveryHistory, Long> {

}
