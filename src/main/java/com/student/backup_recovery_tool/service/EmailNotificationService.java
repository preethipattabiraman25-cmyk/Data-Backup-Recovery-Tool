
package com.student.backup_recovery_tool.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.notification.recipient}")
    private String recipientEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBackupSuccess(String fileName, String location) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Backup Successful - Backup Recovery Tool");

        message.setText(
                "Your backup was created successfully.\n\n"
                + "File: " + fileName + "\n"
                + "Storage Location: " + location + "\n\n"
                + "Backup Recovery Tool"
        );

        mailSender.send(message);
    }

    public void sendBackupFailure(String fileName, String error) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Backup Failed - Backup Recovery Tool");

        message.setText(
                "Your backup operation failed.\n\n"
                + "File: " + fileName + "\n"
                + "Error: " + error + "\n\n"
                + "Please check your application."
        );

        mailSender.send(message);
    }
}
