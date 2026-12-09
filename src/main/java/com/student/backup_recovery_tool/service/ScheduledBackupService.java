
package com.student.backup_recovery_tool.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ScheduledBackupService {

    private final FileBackupService fileBackupService;
    private final BackupHistoryService backupHistoryService;
    private final OperationLogService operationLogService;
    private final EmailNotificationService emailNotificationService;

    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY = 2000;

    // Scheduled backup is enabled by default
    private final AtomicBoolean schedulingEnabled =
            new AtomicBoolean(true);

    public ScheduledBackupService(
            FileBackupService fileBackupService,
            BackupHistoryService backupHistoryService,
            OperationLogService operationLogService,
            EmailNotificationService emailNotificationService) {

        this.fileBackupService = fileBackupService;
        this.backupHistoryService = backupHistoryService;
        this.operationLogService = operationLogService;
        this.emailNotificationService = emailNotificationService;
    }

    // Pause future scheduled backups
    public void pauseScheduledBackup() {

        schedulingEnabled.set(false);

        operationLogService.saveLog(
                "SCHEDULER",
                "PAUSED",
                "Automatic scheduled backups paused"
        );
    }

    // Resume scheduled backups
    public void resumeScheduledBackup() {

        schedulingEnabled.set(true);

        operationLogService.saveLog(
                "SCHEDULER",
                "RUNNING",
                "Automatic scheduled backups resumed"
        );
    }

    // Check scheduler status
    public boolean isSchedulingEnabled() {
        return schedulingEnabled.get();
    }

    // Automatic backup runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void performScheduledBackup() {

        // Skip backup when paused
        if (!schedulingEnabled.get()) {
            return;
        }

        String fileName = "notes.txt";
        String storageLocation = "location1";

        String result = null;
        IOException finalError = null;

        // Retry mechanism
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {

            try {

                result = fileBackupService.createBackup(
                        fileName,
                        storageLocation
                );

                operationLogService.saveLog(
                        "SCHEDULED BACKUP",
                        "SUCCESS",
                        "Backup successful on attempt "
                                + attempt + ". " + result
                );

                finalError = null;
                break;

            } catch (IOException e) {

                finalError = e;

                operationLogService.saveLog(
                        "SCHEDULED BACKUP RETRY",
                        "FAILED",
                        "Attempt " + attempt + " failed: "
                                + e.getMessage()
                );

                if (attempt < MAX_RETRIES) {

                    try {
                        Thread.sleep(RETRY_DELAY);

                    } catch (InterruptedException interruptedException) {

                        Thread.currentThread().interrupt();

                        finalError = new IOException(
                                "Scheduled backup retry interrupted.",
                                interruptedException
                        );

                        break;
                    }
                }
            }
        }

        // Record final backup result
        if (finalError == null) {

            backupHistoryService.saveBackup(
                    fileName,
                    fileName,
                    storageLocation,
                    "SUCCESS"
            );

            sendSuccessNotification(fileName, storageLocation);

        } else {

            backupHistoryService.saveBackup(
                    fileName,
                    fileName,
                    storageLocation,
                    "FAILED"
            );

            operationLogService.saveLog(
                    "SCHEDULED BACKUP",
                    "FAILED",
                    "Backup failed after retries: "
                            + finalError.getMessage()
            );

            sendFailureNotification(
                    fileName,
                    finalError.getMessage()
            );
        }
    }

    // Success email notification
    private void sendSuccessNotification(
            String fileName,
            String storageLocation) {

        try {

            emailNotificationService.sendBackupSuccess(
                    fileName,
                    storageLocation
            );

            operationLogService.saveLog(
                    "SCHEDULED BACKUP EMAIL",
                    "SUCCESS",
                    "Success notification email sent"
            );

        } catch (Exception e) {

            operationLogService.saveLog(
                    "SCHEDULED BACKUP EMAIL",
                    "FAILED",
                    e.getMessage()
            );
        }
    }

    // Failure email notification
    private void sendFailureNotification(
            String fileName,
            String errorMessage) {

        try {

            emailNotificationService.sendBackupFailure(
                    fileName,
                    errorMessage
            );

            operationLogService.saveLog(
                    "SCHEDULED FAILURE EMAIL",
                    "SUCCESS",
                    "Failure notification email sent"
            );

        } catch (Exception e) {

            operationLogService.saveLog(
                    "SCHEDULED FAILURE EMAIL",
                    "FAILED",
                    e.getMessage()
            );
        }
    }
}
