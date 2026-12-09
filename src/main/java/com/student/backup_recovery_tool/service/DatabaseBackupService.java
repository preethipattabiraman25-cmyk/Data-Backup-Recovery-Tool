
package com.student.backup_recovery_tool.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DatabaseBackupService {

    private static final String MYSQLDUMP_PATH =
            "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe";

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Value("${spring.datasource.username}")
    private String databaseUsername;

    @Value("${spring.datasource.password}")
    private String databasePassword;

    public String createDatabaseBackup() throws IOException {

        Path backupFolder = Path.of("database-backups")
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(backupFolder);

        String databaseName = extractDatabaseName(databaseUrl);

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );

        Path backupFile = backupFolder.resolve(
                databaseName + "_" + timestamp + ".sql"
        );

        List<String> command = new ArrayList<>();

        command.add(MYSQLDUMP_PATH);
        command.add("--host=localhost");
        command.add("--port=3306");
        command.add("--user=" + databaseUsername);
        command.add("--result-file=" + backupFile.toAbsolutePath());
        command.add("--databases");
        command.add(databaseName);

        ProcessBuilder processBuilder =
                new ProcessBuilder(command);

        // Supply password through the process environment,
        // rather than exposing it in the command arguments.
        processBuilder.environment().put(
                "MYSQL_PWD",
                databasePassword
        );

        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        String output;

        try (var reader = process.inputReader()) {
            output = reader.lines()
                    .reduce("", (a, b) -> a + b + System.lineSeparator());
        }

        try {
            int exitCode = process.waitFor();

            if (exitCode != 0 ||
                    !Files.isRegularFile(backupFile) ||
                    Files.size(backupFile) == 0) {

                Files.deleteIfExists(backupFile);

                throw new IOException(
                        "Database backup failed. " + output
                );
            }

            return "Database backup successful: " + backupFile;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Files.deleteIfExists(backupFile);

            throw new IOException(
                    "Database backup was interrupted.", e
            );
        }
    }

    private String extractDatabaseName(String url)
            throws IOException {

        Pattern pattern = Pattern.compile(
                "^jdbc:mysql://[^/]+/([^?]+)"
        );

        Matcher matcher = pattern.matcher(url);

        if (!matcher.find()) {
            throw new IOException(
                    "Invalid MySQL database URL."
            );
        }

        return matcher.group(1);
    }
}
