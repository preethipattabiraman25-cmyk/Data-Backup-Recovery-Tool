
package com.student.backup_recovery_tool.service;

import com.student.backup_recovery_tool.entity.BackupConfiguration;
import com.student.backup_recovery_tool.repository.BackupConfigurationRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BackupConfigurationService {

    private final BackupConfigurationRepository repository;

    public BackupConfigurationService(
            BackupConfigurationRepository repository) {
        this.repository = repository;
    }

    public BackupConfiguration saveConfiguration(
            String fileName,
            String storageLocation) {

        // Validate file name
        if (fileName == null ||
                !fileName.matches("[a-zA-Z0-9._-]+") ||
                fileName.equals(".") ||
                fileName.equals("..")) {

            throw new IllegalArgumentException("Invalid file name!");
        }

        // Validate storage location
        if (!"location1".equals(storageLocation) &&
                !"location2".equals(storageLocation)) {

            throw new IllegalArgumentException("Invalid storage location!");
        }

        // Prevent duplicate configurations
        if (repository.existsByFileNameAndStorageLocation(
                fileName, storageLocation)) {

            throw new IllegalArgumentException(
                    "This backup configuration already exists!"
            );
        }

        BackupConfiguration configuration =
                new BackupConfiguration();

        configuration.setFileName(fileName);
        configuration.setStorageLocation(storageLocation);

        return repository.save(configuration);
    }

    public List<BackupConfiguration> getAllConfigurations() {
        return repository.findAll();
    }
}
