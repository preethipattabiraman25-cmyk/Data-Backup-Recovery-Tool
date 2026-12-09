
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;
import org.apache.commons.io.FileUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FileBackupService {

    private final ZipCompressionService zipCompressionService;

    public FileBackupService(ZipCompressionService zipCompressionService) {
        this.zipCompressionService = zipCompressionService;
    }

    // Individual file backup
    public String createBackup() throws IOException {
        return createBackup("notes.txt", "location1");
    }

    public String createBackup(String fileName) throws IOException {
        return createBackup(fileName, "location1");
    }

    public String createBackup(
            String fileName,
            String storageLocation) throws IOException {

        if (fileName == null ||
                !fileName.matches("[a-zA-Z0-9._-]+") ||
                fileName.equals(".") ||
                fileName.equals("..")) {
            throw new IOException("Invalid file name!");
        }

        if (!"location1".equals(storageLocation) &&
                !"location2".equals(storageLocation)) {
            throw new IOException("Invalid storage location!");
        }

        Path sourceFolder = Path.of("sample-data")
                .toAbsolutePath().normalize();

        Path source = sourceFolder.resolve(fileName).normalize();

        if (!source.startsWith(sourceFolder) ||
                !Files.isRegularFile(source)) {
            throw new IOException("Source file not found!");
        }

        if (!Files.isReadable(source)) {
            throw new IOException("Source file cannot be read!");
        }

        Path destinationFolder = Path.of(
                "backup-storage", storageLocation)
                .toAbsolutePath().normalize();

        Files.createDirectories(destinationFolder);

        Path destination = destinationFolder.resolve(fileName + "-backup");
        Path zipFile = destinationFolder.resolve(fileName + "-backup.zip");

        try {
            Files.copy(
                    source,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            Files.deleteIfExists(zipFile);

            String zipResult = zipCompressionService.compressFile(
                    destination,
                    zipFile
            );

            if (!Files.isRegularFile(zipFile) ||
                    Files.size(zipFile) == 0) {
                throw new IOException("ZIP file was not created correctly!");
            }

            return "Backup created successfully in "
                    + storageLocation + ". " + zipResult;

        } catch (IOException e) {
            Files.deleteIfExists(zipFile);

            throw new IOException(
                    "Backup operation failed: " + e.getMessage(), e
            );
        }
    }

    // Folder backup using Apache Commons IO and Zip4j
    public String createFolderBackup(
            String folderName,
            String storageLocation) throws IOException {

        if (folderName == null ||
                !folderName.matches("[a-zA-Z0-9_-]+") ||
                folderName.equals(".") ||
                folderName.equals("..")) {
            throw new IOException("Invalid folder name!");
        }

        if (!"location1".equals(storageLocation) &&
                !"location2".equals(storageLocation)) {
            throw new IOException("Invalid storage location!");
        }

        Path sourceFolder = Path.of("sample-data")
                .toAbsolutePath().normalize();

        Path source = sourceFolder.resolve(folderName).normalize();

        if (!source.startsWith(sourceFolder) ||
                !Files.isDirectory(source) ||
                !Files.isReadable(source)) {
            throw new IOException("Source folder not found or cannot be read!");
        }

        Path destinationFolder = Path.of(
                "backup-storage", storageLocation)
                .toAbsolutePath().normalize();

        Files.createDirectories(destinationFolder);

        Path zipFile = destinationFolder.resolve(
                folderName + "-backup.zip"
        );

        Path temporaryFolder = destinationFolder.resolve(
                folderName + "-temporary"
        );

        try {
            // Remove previous temporary folder
            if (Files.exists(temporaryFolder)) {
                FileUtils.deleteDirectory(temporaryFolder.toFile());
            }

            Files.createDirectories(temporaryFolder);

            // Create a folder inside temporary storage
            Path copiedFolder = temporaryFolder.resolve(folderName);

            // Apache Commons IO: Copy complete folder
            FileUtils.copyDirectory(
                    source.toFile(),
                    copiedFolder.toFile()
            );

            // Zip4j: Compress the copied folder
            String result = zipCompressionService.compressFolder(
                    temporaryFolder,
                    zipFile
            );

            if (!Files.isRegularFile(zipFile) ||
                    Files.size(zipFile) == 0) {
                throw new IOException("Folder ZIP was not created correctly!");
            }

            return "Folder backup successful using Apache Commons IO. "
                    + result;

        } catch (Exception e) {

            Files.deleteIfExists(zipFile);

            throw new IOException(
                    "Folder backup failed: " + e.getMessage(), e
            );

        } finally {

            // Apache Commons IO: Remove temporary folder
            if (Files.exists(temporaryFolder)) {
                FileUtils.deleteDirectory(temporaryFolder.toFile());
            }
        }
    }
}
