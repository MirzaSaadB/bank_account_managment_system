package com.saad.bank_account_managment_system_.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        // Create a MimeMessage for sending HTML content
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper;

        try {
            helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // Set to true to indicate HTML

            // Send the email
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
            // Handle the exception (e.g., logging or rethrowing)
        }
    }

    // Optionally, you could create a method for building HTML content
    public String buildHtmlEmail(String name, String verificationLink) {
        return "<html>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "<h2 style='color: #4CAF50;'>Hello " + name + ",</h2>" +
                "<p>Thank you for registering with our bank account management system!</p>" +
                "<p>To verify your account, please click the link below:</p>" +
                "<p><a href='" + verificationLink + "' style='background-color: #4CAF50; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;'>Verify Account</a></p>" +
                "<p>If you did not request this email, please ignore it.</p>" +
                "<p>Best regards,<br/>The Bank Account Management Team</p>" +
                "</body>" +
                "</html>";
    }
}
