
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class ChecksumVerificationService {

    private final ChecksumService checksumService;

    public ChecksumVerificationService(
            ChecksumService checksumService) {
        this.checksumService = checksumService;
    }

    public boolean verifyChecksum(
            Path originalFile,
            Path backupFile) throws IOException {

        String originalHash =
                checksumService.calculateSHA256(originalFile);

        String backupHash =
                checksumService.calculateSHA256(backupFile);

        return originalHash.equals(backupHash);
    }
}
