
package com.student.backup_recovery_tool;

import com.student.backup_recovery_tool.entity.BackupHistory;
import com.student.backup_recovery_tool.entity.BackupConfiguration;

import com.student.backup_recovery_tool.service.FileBackupService;
import com.student.backup_recovery_tool.service.FileRecoveryService;
import com.student.backup_recovery_tool.service.BackupHistoryService;
import com.student.backup_recovery_tool.service.BackupConfigurationService;
import com.student.backup_recovery_tool.service.OperationLogService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/backups")
public class BackupController {

    private final FileBackupService fileBackupService;
    private final FileRecoveryService fileRecoveryService;
    private final BackupHistoryService backupHistoryService;
    private final BackupConfigurationService backupConfigurationService;
    private final OperationLogService operationLogService;

    public BackupController(
            FileBackupService fileBackupService,
            FileRecoveryService fileRecoveryService,
            BackupHistoryService backupHistoryService,
            BackupConfigurationService backupConfigurationService,
            OperationLogService operationLogService) {

        this.fileBackupService = fileBackupService;
        this.fileRecoveryService = fileRecoveryService;
        this.backupHistoryService = backupHistoryService;
        this.backupConfigurationService = backupConfigurationService;
        this.operationLogService = operationLogService;
    }

    // Request data for backup and restore
    public static class BackupRequest {

        private String fileName;
        private String storageLocation;

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getStorageLocation() {
            return storageLocation;
        }

        public void setStorageLocation(String storageLocation) {
            this.storageLocation = storageLocation;
        }
    }

    // 1. Manual File Backup API
    @PostMapping("/manual")
    public ResponseEntity<Map<String, String>> manualBackup(
            @RequestBody BackupRequest request) {

        String fileName = request.getFileName();
        String storageLocation = request.getStorageLocation();

        try {
            String result = fileBackupService.createBackup(
                    fileName, storageLocation
            );

            backupHistoryService.saveBackup(
                    fileName,
                    fileName,
                    storageLocation,
                    "SUCCESS"
            );

            operationLogService.saveLog(
                    "REST API BACKUP", "SUCCESS", result
            );

            return ResponseEntity.ok(
                    Map.of("status", "SUCCESS", "message", result)
            );

        } catch (IOException e) {

            backupHistoryService.saveBackup(
                    fileName,
                    fileName,
                    storageLocation,
                    "FAILED"
            );

            operationLogService.saveLog(
                    "REST API BACKUP", "FAILED", e.getMessage()
            );

            return ResponseEntity.badRequest().body(
                    Map.of("status", "FAILED",
                           "message", e.getMessage())
            );
        }
    }

    // 2. File Restore API
    @PostMapping("/restore")
    public ResponseEntity<Map<String, String>> restoreBackup(
            @RequestBody BackupRequest request) {

        try {
            String result = fileRecoveryService.restoreBackup(
                    request.getFileName(),
                    request.getStorageLocation()
            );

            operationLogService.saveLog(
                    "REST API RESTORE", "SUCCESS", result
            );

            return ResponseEntity.ok(
                    Map.of("status", "SUCCESS", "message", result)
            );

        } catch (IOException e) {

            operationLogService.saveLog(
                    "REST API RESTORE", "FAILED", e.getMessage()
            );

            return ResponseEntity.badRequest().body(
                    Map.of("status", "FAILED",
                           "message", e.getMessage())
            );
        }
    }

    // 3. Save Backup Configuration API
    @PostMapping("/configurations")
    public ResponseEntity<?> saveConfiguration(
            @RequestBody BackupRequest request) {

        try {
            BackupConfiguration configuration =
                    backupConfigurationService.saveConfiguration(
                            request.getFileName(),
                            request.getStorageLocation()
                    );

            operationLogService.saveLog(
                    "REST API CONFIGURATION",
                    "SUCCESS",
                    "Backup configuration saved"
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(configuration);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("status", "FAILED",
                           "message", e.getMessage())
            );
        }
    }

    // 4. View All Backup Configurations API
    @GetMapping("/configurations")
    public ResponseEntity<List<BackupConfiguration>>
            getConfigurations() {

        return ResponseEntity.ok(
                backupConfigurationService.getAllConfigurations()
        );
    }

    // 5. View Backup History API
    @GetMapping("/history")
    public ResponseEntity<List<BackupHistory>> getBackupHistory() {

        return ResponseEntity.ok(
                backupHistoryService.getAllBackups()
        );
    }
}
