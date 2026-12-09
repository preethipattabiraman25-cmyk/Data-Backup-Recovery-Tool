
package com.student.backup_recovery_tool.repository;

import com.student.backup_recovery_tool.entity.NotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationSettingsRepository
        extends JpaRepository<NotificationSettings, Long> {

}
