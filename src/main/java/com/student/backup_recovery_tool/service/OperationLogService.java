
package com.student.backup_recovery_tool.service;

import com.student.backup_recovery_tool.entity.OperationLog;
import com.student.backup_recovery_tool.repository.OperationLogRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OperationLogService {

    private final OperationLogRepository repository;

    public OperationLogService(OperationLogRepository repository) {
        this.repository = repository;
    }

    public void saveLog(String operationType, String status, String message) {

        OperationLog log = new OperationLog();

        log.setOperationType(operationType);
        log.setStatus(status);
        log.setMessage(message);

        repository.save(log);
    }

    public List<OperationLog> getAllLogs() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}
