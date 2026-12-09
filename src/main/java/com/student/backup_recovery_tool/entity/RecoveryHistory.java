
package com.student.backup_recovery_tool.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recovery_history")
public class RecoveryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String recoveryLocation;

    private String status;

    private String message;

    private LocalDateTime recoveredAt;

    public RecoveryHistory() {
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getRecoveryLocation() {
        return recoveryLocation;
    }

    public void setRecoveryLocation(String recoveryLocation) {
        this.recoveryLocation = recoveryLocation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getRecoveredAt() {
        return recoveredAt;
    }

    @PrePersist
    public void setRecoveredAt() {
        this.recoveredAt = LocalDateTime.now();
    }
}
