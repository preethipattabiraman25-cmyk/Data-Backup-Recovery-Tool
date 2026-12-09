
package com.student.backup_recovery_tool.service;

import com.student.backup_recovery_tool.entity.BackupHistory;
import com.student.backup_recovery_tool.repository.BackupHistoryRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BackupHistoryService {

    private final BackupHistoryRepository repository;

    public BackupHistoryService(BackupHistoryRepository repository) {
        this.repository = repository;
    }

    // Save backup operation details
    public BackupHistory saveBackup(
            String backupName,
            String fileName,
            String storageLocation,
            String status) {

        BackupHistory backup = new BackupHistory();

        backup.setBackupName(backupName);
        backup.setFileName(fileName);
        backup.setStorageLocation(storageLocation);
        backup.setStatus(status);

        return repository.save(backup);
    }

    // Display newest backup records first
    public List<BackupHistory> getAllBackups() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}
