
package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.BackupConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BackupConfigurationRepository
        extends JpaRepository<BackupConfiguration, Long> {

    boolean existsByFileNameAndStorageLocation(
            String fileName,
            String storageLocation
    );
}
