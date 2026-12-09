
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FileRecoveryService {

    public String restoreBackup() throws IOException {
        return restoreBackup("notes.txt", "location1");
    }

    public String restoreBackup(
            String fileName,
            String storageLocation) throws IOException {

        // Validate file name
        if (fileName == null ||
                !fileName.matches("[a-zA-Z0-9._-]+") ||
                fileName.equals(".") ||
                fileName.equals("..")) {

            throw new IOException("Invalid file name!");
        }

        // Validate storage location
        if (!"location1".equals(storageLocation) &&
                !"location2".equals(storageLocation)) {

            throw new IOException("Invalid storage location!");
        }

        try {
            Path backupFolder =
                    Path.of("backup-storage", storageLocation)
                            .toAbsolutePath()
                            .normalize();

            Path backupFile =
                    backupFolder.resolve(fileName + "-backup")
                            .normalize();

            // Validate backup file
            if (!backupFile.startsWith(backupFolder) ||
                    !Files.isRegularFile(backupFile)) {

                throw new IOException("Backup file not found!");
            }

            if (!Files.isReadable(backupFile)) {
                throw new IOException("Backup file cannot be read!");
            }

            // Create restore folder
            Path restoreFolder =
                    Path.of("sample-data")
                            .toAbsolutePath()
                            .normalize();

            Files.createDirectories(restoreFolder);

            // Restore using a separate filename
            Path restoreFile =
                    restoreFolder.resolve("restored-" + fileName)
                            .normalize();

            if (!restoreFile.startsWith(restoreFolder)) {
                throw new IOException("Invalid restore destination!");
            }

            Files.copy(
                    backupFile,
                    restoreFile,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return "File restored successfully from "
                    + storageLocation + "!";

        } catch (IOException e) {
            throw new IOException(
                    "File recovery failed: " + e.getMessage(), e
            );
        } catch (RuntimeException e) {
            throw new IOException(
                    "Unexpected recovery error: " + e.getMessage(), e
            );
        }
    }
}
