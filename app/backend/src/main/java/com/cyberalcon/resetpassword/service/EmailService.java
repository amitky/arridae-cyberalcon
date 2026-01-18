package com.cyberalcon.resetpassword.service;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    String changePasswordLink = "http://localhost:4200/login";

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

    public void sendNewUserCredentialsEmail(
            String to,
            String name,
            String username,
            String password,
            String changePasswordLink
    ) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Your Account Credentials");

        message.setText(
                "Dear " + name + ",\n\n" +
                        "Your account has been created.\n\n" +
                        "Username: " + username + "\n" +
                        "Temporary Password: " + password + "\n\n" +
                        "Please change your password using the link below:\n" +
                        changePasswordLink +
                        "For security reasons, change your password immediately after login.\n\n" +
                        "Regards,\n" +
                        "CyberAlcon Team"
        );

        mailSender.send(message);
    }

    public void sendClientOnboardingEmail(
            String to,
            String clientName,
            List<ClientSubscriptionWithModulesResponse> subscriptions
    ) {

        StringBuilder body = new StringBuilder();

        body.append("Dear ").append(clientName).append(",\n\n");
        body.append("Welcome to Arridae Infose Security Platform.\n\n");
        body.append("Your organization has been successfully onboarded with the following access details:\n\n");

        body.append("========================================\n");
        body.append("CLIENT DETAILS\n");
        body.append("========================================\n");
        body.append("Client Name : ").append(clientName).append("\n");
        body.append("Registered Email : ").append(to).append("\n\n");

        body.append("========================================\n");
        body.append("SUBSCRIPTIONS & MODULE ACCESS\n");
        body.append("========================================\n\n");

        for (ClientSubscriptionWithModulesResponse subscription : subscriptions) {

            body.append("► Subscription: ")
                    .append(subscription.getSubscriptionName())
                    .append(" (")
                    .append(subscription.getSubscriptionCode())
                    .append(")\n");

            body.append("  Base URL: ")
                    .append(subscription.getSubscriptionUrl())
                    .append("\n");

            if (subscription.getSubSubscriptions() == null ||
                    subscription.getSubSubscriptions().isEmpty()) {

                body.append("  - No sub-modules assigned\n");

            } else {
                body.append("  Sub-Modules:\n");
                for (var sub : subscription.getSubSubscriptions()) {
                    body.append("    • ")
                            .append(sub.getName())
                            .append(" (")
                            .append(sub.getCode())
                            .append(")\n");
                    body.append("      URL: ")
                            .append(sub.getExternalUrl())
                            .append("\n");
                }
            }
            body.append("\n");
        }

        body.append("========================================\n");
        body.append("NEXT STEPS\n");
        body.append("========================================\n");
        body.append("• Login using your assigned credentials\n");
        body.append("• Access only the modules listed above\n");
        body.append("• Contact support for any access issues\n\n");

        body.append("Regards,\n");
        body.append("Arridae Infose Security Team\n");
        body.append("--------------------------------------------------\n");
        body.append("This is an automated email. Please do not reply.");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Welcome to Arridae Infose | Client Access Details");
        message.setText(body.toString());

        mailSender.send(message);
    }


}
