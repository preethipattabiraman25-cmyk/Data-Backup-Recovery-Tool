
package com.student.backup_recovery_tool;

import com.student.backup_recovery_tool.entity.BackupHistory;
import com.student.backup_recovery_tool.entity.OperationLog;
import com.student.backup_recovery_tool.entity.BackupConfiguration;

import com.student.backup_recovery_tool.service.BackupHistoryService;
import com.student.backup_recovery_tool.service.FileBackupService;
import com.student.backup_recovery_tool.service.FileRecoveryService;
import com.student.backup_recovery_tool.service.BackupVerificationService;
import com.student.backup_recovery_tool.service.OperationLogService;
import com.student.backup_recovery_tool.service.ScheduledBackupService;
import com.student.backup_recovery_tool.service.BackupConfigurationService;
import com.student.backup_recovery_tool.service.ZipExtractionService;
import com.student.backup_recovery_tool.service.EmailNotificationService;
import com.student.backup_recovery_tool.service.DatabaseBackupService;
import com.student.backup_recovery_tool.service.StorageStatisticsService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Controller
public class HomeController {

    private final BackupHistoryService service;
    private final FileBackupService fileBackupService;
    private final FileRecoveryService fileRecoveryService;
    private final BackupVerificationService backupVerificationService;
    private final OperationLogService operationLogService;
    private final BackupConfigurationService backupConfigurationService;
    private final ZipExtractionService zipExtractionService;
    private final EmailNotificationService emailNotificationService;
    private final DatabaseBackupService databaseBackupService;
    private final ScheduledBackupService scheduledBackupService;
    private final StorageStatisticsService storageStatisticsService;
    public HomeController(
            BackupHistoryService service,
            FileBackupService fileBackupService,
            FileRecoveryService fileRecoveryService,
            BackupVerificationService backupVerificationService,
            OperationLogService operationLogService,
            BackupConfigurationService backupConfigurationService,
            ZipExtractionService zipExtractionService,
            EmailNotificationService emailNotificationService,
            DatabaseBackupService databaseBackupService,
            ScheduledBackupService scheduledBackupService,
            StorageStatisticsService storageStatisticsService) {

        this.service = service;
        this.fileBackupService = fileBackupService;
        this.fileRecoveryService = fileRecoveryService;
        this.backupVerificationService = backupVerificationService;
        this.operationLogService = operationLogService;
        this.backupConfigurationService = backupConfigurationService;
        this.zipExtractionService = zipExtractionService;
        this.emailNotificationService = emailNotificationService;
        this.databaseBackupService = databaseBackupService;
        this.scheduledBackupService = scheduledBackupService;
        this.storageStatisticsService = storageStatisticsService;
    }

    // Display Dashboard
    @GetMapping("/")
    public String home(Model model) {

        List<BackupHistory> backups = service.getAllBackups();
        List<OperationLog> logs = operationLogService.getAllLogs();
        List<BackupConfiguration> configurations =
                backupConfigurationService.getAllConfigurations();

        model.addAttribute("backups", backups);
        model.addAttribute("totalBackups", backups.size());
        model.addAttribute("logs", logs);
        model.addAttribute("configurations", configurations);

        // Scheduled backup status
        model.addAttribute(
                "schedulerRunning",
                scheduledBackupService.isSchedulingEnabled()
        );

        // Storage statistics
        model.addAttribute("location1Size", storageStatisticsService.getLocation1Size());
        model.addAttribute("location2Size", storageStatisticsService.getLocation2Size());
        model.addAttribute("databaseBackupSize", storageStatisticsService.getDatabaseBackupSize());

        return "index";
    }

    // Create Backup Record
    @PostMapping("/create-backup")
    public String createBackup(@RequestParam String backupName) {
        return "redirect:/";
    }

    // Run File Backup
    @PostMapping("/run-file-backup")
    public String runFileBackup(
            @RequestParam(defaultValue = "notes.txt") String fileName,
            @RequestParam(defaultValue = "location1") String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            String result = fileBackupService.createBackup(
                    fileName, storageLocation
            );

            service.saveBackup(
                    fileName, fileName, storageLocation, "SUCCESS"
            );

            operationLogService.saveLog("BACKUP", "SUCCESS", result);

            try {
                emailNotificationService.sendBackupSuccess(
                        fileName, storageLocation
                );

                operationLogService.saveLog(
                        "EMAIL",
                        "SUCCESS",
                        "Backup success notification email sent"
                );

            } catch (Exception emailError) {
                operationLogService.saveLog(
                        "EMAIL",
                        "FAILED",
                        "Email notification failed: "
                                + emailError.getMessage()
                );
            }

            redirectAttributes.addFlashAttribute("message", result);

        } catch (IOException e) {

            service.saveBackup(
                    fileName, fileName, storageLocation, "FAILED"
            );

            operationLogService.saveLog(
                    "BACKUP", "FAILED", e.getMessage()
            );

            try {
                emailNotificationService.sendBackupFailure(
                        fileName, e.getMessage()
                );

                operationLogService.saveLog(
                        "EMAIL",
                        "SUCCESS",
                        "Backup failure notification email sent"
                );

            } catch (Exception emailError) {
                operationLogService.saveLog(
                        "EMAIL",
                        "FAILED",
                        "Email notification failed: "
                                + emailError.getMessage()
                );
            }

            redirectAttributes.addFlashAttribute(
                    "message", "Backup failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Run Folder Backup
    @PostMapping("/run-folder-backup")
    public String runFolderBackup(
            @RequestParam(defaultValue = "test-folder") String folderName,
            @RequestParam(defaultValue = "location1") String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            String result = fileBackupService.createFolderBackup(
                    folderName, storageLocation
            );

            operationLogService.saveLog(
                    "FOLDER BACKUP", "SUCCESS", result
            );

            redirectAttributes.addFlashAttribute("message", result);

        } catch (IOException e) {

            operationLogService.saveLog(
                    "FOLDER BACKUP", "FAILED", e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Folder backup failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Restore Backup File
    @PostMapping("/restore-file")
    public String restoreFile(
            @RequestParam(defaultValue = "notes.txt") String fileName,
            @RequestParam(defaultValue = "location1") String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            String result = fileRecoveryService.restoreBackup(
                    fileName, storageLocation
            );

            operationLogService.saveLog("RESTORE", "SUCCESS", result);
            redirectAttributes.addFlashAttribute("message", result);

        } catch (IOException e) {

            operationLogService.saveLog(
                    "RESTORE", "FAILED", e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "message", "Restore failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Verify Backup File
    @PostMapping("/verify-backup")
    public String verifyBackup(
            @RequestParam(defaultValue = "notes.txt") String fileName,
            @RequestParam(defaultValue = "location1") String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            String result = backupVerificationService.verifyBackup(
                    fileName, storageLocation
            );

            String status = result.startsWith("Backup verified")
                    ? "SUCCESS" : "FAILED";

            operationLogService.saveLog("VERIFY", status, result);
            redirectAttributes.addFlashAttribute("message", result);

        } catch (IOException e) {

            operationLogService.saveLog(
                    "VERIFY", "FAILED", e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "message", "Verification failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Extract ZIP Backup
    @PostMapping("/extract-zip")
    public String extractZip(
            @RequestParam(defaultValue = "notes.txt") String fileName,
            @RequestParam(defaultValue = "location1") String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            if (fileName == null
                    || !fileName.matches("[a-zA-Z0-9._-]+")
                    || fileName.equals(".")
                    || fileName.equals("..")) {
                throw new IOException("Invalid file name!");
            }

            if (!"location1".equals(storageLocation)
                    && !"location2".equals(storageLocation)) {
                throw new IOException("Invalid storage location!");
            }

            Path zipFile = Path.of(
                    "backup-storage",
                    storageLocation,
                    fileName + "-backup.zip"
            );

            Path outputFolder = Path.of(
                    "sample-data",
                    "extracted"
            );

            String result = zipExtractionService.extractZip(
                    zipFile, outputFolder
            );

            operationLogService.saveLog(
                    "ZIP EXTRACTION", "SUCCESS", result
            );

            redirectAttributes.addFlashAttribute("message", result);

        } catch (IOException e) {

            operationLogService.saveLog(
                    "ZIP EXTRACTION", "FAILED", e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "message",
                    "ZIP extraction failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Save Backup Configuration
    @PostMapping("/save-configuration")
    public String saveConfiguration(
            @RequestParam String fileName,
            @RequestParam String storageLocation,
            RedirectAttributes redirectAttributes) {

        try {
            backupConfigurationService.saveConfiguration(
                    fileName, storageLocation
            );

            operationLogService.saveLog(
                    "CONFIGURATION",
                    "SUCCESS",
                    "Backup configuration saved successfully"
            );

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Backup configuration saved successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Configuration failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Run MySQL Database Backup
    @PostMapping("/run-database-backup")
    public String runDatabaseBackup(
            RedirectAttributes redirectAttributes) {

        try {
            String result =
                    databaseBackupService.createDatabaseBackup();

            operationLogService.saveLog(
                    "DATABASE BACKUP",
                    "SUCCESS",
                    result
            );

            redirectAttributes.addFlashAttribute("message", result);

        } catch (Exception e) {

            operationLogService.saveLog(
                    "DATABASE BACKUP",
                    "FAILED",
                    "Database backup failed: " + e.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Database backup failed: " + e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Pause automatic scheduled backups
    @PostMapping("/pause-scheduled-backup")
    public String pauseScheduledBackup(
            RedirectAttributes redirectAttributes) {

        scheduledBackupService.pauseScheduledBackup();

        redirectAttributes.addFlashAttribute(
                "message",
                "Automatic scheduled backups paused successfully!"
        );

        return "redirect:/";
    }

    // Resume automatic scheduled backups
    @PostMapping("/resume-scheduled-backup")
    public String resumeScheduledBackup(
            RedirectAttributes redirectAttributes) {

        scheduledBackupService.resumeScheduledBackup();

        redirectAttributes.addFlashAttribute(
                "message",
                "Automatic scheduled backups resumed successfully!"
        );

        return "redirect:/";
    }
}
