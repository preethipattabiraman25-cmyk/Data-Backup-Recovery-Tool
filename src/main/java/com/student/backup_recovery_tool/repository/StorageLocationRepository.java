
package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorageLocationRepository
        extends JpaRepository<StorageLocation, Long> {

}
