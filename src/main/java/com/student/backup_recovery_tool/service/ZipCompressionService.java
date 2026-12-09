
package com.student.backup_recovery_tool.service;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionMethod;
import net.lingala.zip4j.model.enums.CompressionLevel;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ZipCompressionService {

    public String compressFile(Path sourceFile, Path zipFile)
            throws IOException {

        if (!Files.isRegularFile(sourceFile)) {
            throw new IOException("Source file does not exist.");
        }

        Path parent = zipFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try {
            Files.deleteIfExists(zipFile);

            ZipParameters parameters = new ZipParameters();
            parameters.setCompressionMethod(CompressionMethod.DEFLATE);
            parameters.setCompressionLevel(CompressionLevel.NORMAL);

            try (ZipFile zip = new ZipFile(zipFile.toFile())) {
                zip.addFile(sourceFile.toFile(), parameters);
            }

            if (!Files.isRegularFile(zipFile)
                    || Files.size(zipFile) == 0) {
                throw new IOException(
                        "ZIP file was not created correctly!");
            }

            return "Zip4j compression successful: "
                    + zipFile.getFileName();

        } catch (Exception e) {
            Files.deleteIfExists(zipFile);

            throw new IOException(
                    "ZIP compression failed: " + e.getMessage(), e);
        }
    }

    public String compressFolder(Path sourceFolder, Path zipFile)
            throws IOException {

        if (!Files.isDirectory(sourceFolder)) {
            throw new IOException("Source folder does not exist.");
        }

        Path parent = zipFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try {
            Files.deleteIfExists(zipFile);

            ZipParameters parameters = new ZipParameters();
            parameters.setCompressionMethod(CompressionMethod.DEFLATE);
            parameters.setCompressionLevel(CompressionLevel.NORMAL);

            try (ZipFile zip = new ZipFile(zipFile.toFile())) {
                zip.addFolder(sourceFolder.toFile(), parameters);
            }

            if (!Files.isRegularFile(zipFile)
                    || Files.size(zipFile) == 0) {
                throw new IOException(
                        "Folder ZIP was not created correctly!");
            }

            return "Folder compression successful: "
                    + zipFile.getFileName();

        } catch (Exception e) {
            Files.deleteIfExists(zipFile);

            throw new IOException(
                    "Folder compression failed: " + e.getMessage(), e);
        }
    }
}
