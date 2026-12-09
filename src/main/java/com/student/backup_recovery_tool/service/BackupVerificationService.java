
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class BackupVerificationService {

    private final ChecksumVerificationService checksumVerificationService;

    public BackupVerificationService(
            ChecksumVerificationService checksumVerificationService) {

        this.checksumVerificationService =
                checksumVerificationService;
    }

    public String verifyBackup() throws IOException {
        return verifyBackup("notes.txt", "location1");
    }

    public String verifyBackup(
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
            Path originalFolder =
                    Path.of("sample-data")
                            .toAbsolutePath()
                            .normalize();

            Path backupFolder =
                    Path.of("backup-storage", storageLocation)
                            .toAbsolutePath()
                            .normalize();

            Path original =
                    originalFolder.resolve(fileName).normalize();

            Path backup =
                    backupFolder.resolve(fileName + "-backup").normalize();

            // Check file paths
            if (!original.startsWith(originalFolder) ||
                    !backup.startsWith(backupFolder)) {

                throw new IOException("Invalid file path!");
            }

            // Check file existence
            if (!Files.isRegularFile(original)) {
                return "Verification failed: Original file not found!";
            }

            if (!Files.isRegularFile(backup)) {
                return "Verification failed: Backup file not found!";
            }

            if (!Files.isReadable(original) ||
                    !Files.isReadable(backup)) {

                throw new IOException("Files cannot be read!");
            }

            // Check 1: Byte-by-byte comparison
            boolean same =
                    Files.mismatch(original, backup) == -1;

            if (!same) {
                return "Verification failed: Files are different!";
            }

            // Check 2: SHA-256 checksum comparison
            boolean checksumMatches =
                    checksumVerificationService.verifyChecksum(
                            original,
                            backup
                    );

            if (!checksumMatches) {
                return "Verification failed: SHA-256 checksum mismatch!";
            }

            return "Backup verified successfully! "
                    + "SHA-256 checksum matched.";

        } catch (IOException e) {
            throw new IOException(
                    "Backup verification error: " + e.getMessage(), e
            );
        } catch (RuntimeException e) {
            throw new IOException(
                    "Unexpected verification error: " + e.getMessage(), e
            );
        }
    }
}
