
package com.student.backup_recovery_tool;

import com.student.backup_recovery_tool.service.FileBackupService;
import com.student.backup_recovery_tool.service.FileRecoveryService;
import com.student.backup_recovery_tool.service.BackupHistoryService;
import com.student.backup_recovery_tool.service.BackupConfigurationService;
import com.student.backup_recovery_tool.service.OperationLogService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class BackupControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FileBackupService fileBackupService;

    @MockitoBean
    private FileRecoveryService fileRecoveryService;

    @MockitoBean
    private BackupHistoryService backupHistoryService;

    @MockitoBean
    private BackupConfigurationService backupConfigurationService;

    @MockitoBean
    private OperationLogService operationLogService;

    @Test
    void testManualBackupApi() throws Exception {

        when(fileBackupService.createBackup(
                "notes.txt", "location1"))
                .thenReturn("Backup created successfully!");

        mockMvc.perform(post("/api/backups/manual")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "fileName": "notes.txt",
                        "storageLocation": "location1"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message")
                        .value("Backup created successfully!"));
    }
}
