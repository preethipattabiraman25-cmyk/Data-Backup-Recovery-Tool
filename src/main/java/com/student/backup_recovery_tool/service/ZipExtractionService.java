
package com.student.backup_recovery_tool.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class ZipExtractionService {

    public String extractZip(Path zipFile, Path outputFolder)
            throws IOException {

        try {
            // Validate ZIP file
            if (zipFile == null || !Files.isRegularFile(zipFile)) {
                throw new IOException("ZIP file not found!");
            }

            if (!Files.isReadable(zipFile)) {
                throw new IOException("ZIP file cannot be read!");
            }

            // Validate output folder
            if (outputFolder == null) {
                throw new IOException("Output folder is invalid!");
            }

            Path safeOutputFolder =
                    outputFolder.toAbsolutePath().normalize();

            Files.createDirectories(safeOutputFolder);

            boolean entryFound = false;

            try (InputStream input = Files.newInputStream(zipFile);
                 ZipInputStream zip = new ZipInputStream(input)) {

                ZipEntry entry;

                while ((entry = zip.getNextEntry()) != null) {

                    entryFound = true;

                    String entryName = entry.getName();

                    if (entryName == null || entryName.isBlank()) {
                        throw new IOException("Invalid ZIP entry name!");
                    }

                    // Handle both slash styles safely
                    entryName = entryName.replace('\\', '/');

                    Path outputFile =
                            safeOutputFolder.resolve(entryName).normalize();

                    // Prevent ZIP path traversal
                    if (!outputFile.startsWith(safeOutputFolder)
                            || outputFile.equals(safeOutputFolder)) {
                        throw new IOException("Invalid ZIP entry path!");
                    }

                    if (entry.isDirectory()) {
                        Files.createDirectories(outputFile);
                    } else {
                        Path parent = outputFile.getParent();

                        if (parent != null) {
                            Files.createDirectories(parent);
                        }

                        Files.copy(
                                zip,
                                outputFile,
                                StandardCopyOption.REPLACE_EXISTING
                        );
                    }

                    zip.closeEntry();
                }
            }

            if (!entryFound) {
                throw new IOException("ZIP file is empty or invalid!");
            }

            return "ZIP extraction completed successfully!";

        } catch (InvalidPathException e) {
            throw new IOException("Invalid file path!", e);

        } catch (IOException e) {
            throw new IOException(
                    "ZIP extraction failed: " + e.getMessage(), e
            );
        }
    }
}
