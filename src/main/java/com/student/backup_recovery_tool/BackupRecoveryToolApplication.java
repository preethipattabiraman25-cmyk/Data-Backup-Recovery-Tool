
package com.student.backup_recovery_tool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BackupRecoveryToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackupRecoveryToolApplication.class, args);
    }

}
