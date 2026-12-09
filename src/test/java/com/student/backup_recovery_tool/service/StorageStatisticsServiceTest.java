package com.student.backup_recovery_tool.service;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class StorageStatisticsServiceTest {

    private final StorageStatisticsService service =
            new StorageStatisticsService();

    @TempDir
    Path temporaryDirectory;

    @Test
    void testGetFolderSize() throws IOException {

        Path file = temporaryDirectory.resolve("test.txt");

        Files.writeString(file, "Hello World");

        long size = service.getFolderSize(
                temporaryDirectory.toString()
        );

        assertEquals(11, size);
    }

    @Test
    void testGetFolderSizeWithNestedFiles() throws IOException {

        Path nestedFolder =
                Files.createDirectories(
                        temporaryDirectory.resolve("nested")
                );

        Files.writeString(
                temporaryDirectory.resolve("file1.txt"),
                "Hello"
        );

        Files.writeString(
                nestedFolder.resolve("file2.txt"),
                "World!"
        );

        long size = service.getFolderSize(
                temporaryDirectory.toString()
        );

        assertEquals(11, size);
    }

    @Test
    void testFormatSizeInKB() {

        String result = service.formatSize(2048);

        assertEquals("2.00 KB", result);
    }

    @Test
    void testFormatSizeInMB() {

        String result = service.formatSize(1048576);

        assertEquals("1.00 MB", result);
    }

    @Test
    void testNonExistingFolderReturnsZero() {

        long size = service.getFolderSize(
                temporaryDirectory.resolve("missing").toString()
        );

        assertEquals(0, size);
    }
}
