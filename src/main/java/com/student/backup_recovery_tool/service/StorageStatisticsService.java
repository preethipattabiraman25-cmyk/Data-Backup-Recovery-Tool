
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@Service
public class StorageStatisticsService {

    public long getFolderSize(String folderPath) {

        Path folder = Path.of(folderPath).toAbsolutePath().normalize();

        if (!Files.exists(folder)) {
            return 0;
        }

        try (Stream<Path> files = Files.walk(folder)) {

            return files
                    .filter(Files::isRegularFile)
                    .mapToLong(path -> {
                        try {
                            return Files.size(path);
                        } catch (IOException e) {
                            return 0;
                        }
                    })
                    .sum();

        } catch (IOException e) {
            return 0;
        }
    }

    public String formatSize(long bytes) {

        double kb = bytes / 1024.0;

        if (kb < 1024) {
            return String.format("%.2f KB", kb);
        }

        double mb = kb / 1024.0;

        if (mb < 1024) {
            return String.format("%.2f MB", mb);
        }

        double gb = mb / 1024.0;

        return String.format("%.2f GB", gb);
    }

    public long getLocation1Size() {
        return getFolderSize("backup-storage/location1");
    }

    public long getLocation2Size() {
        return getFolderSize("backup-storage/location2");
    }

    public long getDatabaseBackupSize() {
        return getFolderSize("database-backups");
    }
}
