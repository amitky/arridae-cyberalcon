package com.cyberalcon.resetpassword.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendPasswordResetEmail(String to, String name, String resetLink) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Reset Your Password");
        message.setText(
                "Dear " + name + ",\n\n" +

                        "We received a request to reset the password for your Arridae Infose account.\n\n" +

                        "To proceed, please click the secure link below:\n" +
                        resetLink + "\n\n" +

                        "This password reset link is valid for 24 hours and can be used only once.\n\n" +

                        "If you did not request a password reset, please ignore this email. " +
                        "Your account remains secure and no changes will be made.\n\n" +

                        "For your security, do not share this link with anyone.\n\n" +

                        "Thank you,\n" +
                        "Regards,\n" +
                        "Arridae Infose Security Team"
        );

        mailSender.send(message);
    }
}
