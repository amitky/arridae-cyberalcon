package com.cyberalcon.resetpassword.service;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    String changePasswordLink = "http://localhost:4200/login";

    public void sendPasswordResetEmail(String to, String name, String resetLink) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreplyarridae@gmail.com");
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
            String password
    ) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreplyarridae@gmail.com");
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

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom("noreplyarridae@gmail.com");

            helper.setTo(to);
            helper.setSubject("Arridae Infosec | Client Onboarding Confirmation");

            StringBuilder html = new StringBuilder();

            //Email Header
            html.append("<html><body style='font-family:Arial, sans-serif; color:#333;'>");

            html.append("<h2 style='color:#0A3D62;'>Welcome to Arridae Infosec Security Platform</h2>");

            html.append("<p>Dear <b>")
                    .append(clientName)
                    .append("</b>,</p>");

            html.append("<p>")
                    .append("We are pleased to inform you that your organization has been successfully ")
                    .append("onboarded to the <b>Arridae Infosec Security Platform</b>.")
                    .append("</p>");

            // Client Details
            html.append("<h3 style='color:#0A3D62;'>Client Details</h3>");
            html.append("<table style='border-collapse:collapse; width:60%;'>");

            html.append("<tr>")
                    .append("<td style='border:1px solid #ccc; padding:8px;'><b>Client Name</b></td>")
                    .append("<td style='border:1px solid #ccc; padding:8px;'>")
                    .append(clientName)
                    .append("</td>")
                    .append("</tr>");

            html.append("<tr>")
                    .append("<td style='border:1px solid #ccc; padding:8px;'><b>Registered Email</b></td>")
                    .append("<td style='border:1px solid #ccc; padding:8px;'>")
                    .append(to)
                    .append("</td>")
                    .append("</tr>");

            html.append("</table>");

            //Subscription Details
            html.append("<h3 style='color:#0A3D62; margin-top:20px;'>Subscription & Module Access</h3>");

            for (ClientSubscriptionWithModulesResponse subscription : subscriptions) {

                // Subscription Info
                html.append("<table style='border-collapse:collapse; width:100%; margin-bottom:15px;'>");

                html.append("<tr style='background-color:#f2f2f2;'>")
                        .append("<th style='border:1px solid #ccc; padding:10px; text-align:left;'>Subscription</th>")
                        .append("<th style='border:1px solid #ccc; padding:10px; text-align:left;'>Access URL</th>")
                        .append("</tr>");

                html.append("<tr>")
                        .append("<td style='border:1px solid #ccc; padding:10px;'>")
                        .append(subscription.getSubscriptionName())
                        .append(" (")
                        .append(subscription.getSubscriptionCode())
                        .append(")</td>")
                        .append("<td style='border:1px solid #ccc; padding:10px;'>")
                        .append(subscription.getSubscriptionUrl())
                        .append("</td>")
                        .append("</tr>");

                html.append("</table>");

                // Sub-Modules
                if (subscription.getSubSubscriptions() != null &&
                        !subscription.getSubSubscriptions().isEmpty()) {

                    html.append("<table style='border-collapse:collapse; width:100%; margin-bottom:25px;'>");

                    html.append("<tr style='background-color:#e8f0fe;'>")
                            .append("<th style='border:1px solid #ccc; padding:8px;'>Module Name</th>")
                            .append("<th style='border:1px solid #ccc; padding:8px;'>Module Code</th>")
                            .append("<th style='border:1px solid #ccc; padding:8px;'>Module URL</th>")
                            .append("</tr>");

                    for (var sub : subscription.getSubSubscriptions()) {
                        html.append("<tr>")
                                .append("<td style='border:1px solid #ccc; padding:8px;'>")
                                .append(sub.getName())
                                .append("</td>")
                                .append("<td style='border:1px solid #ccc; padding:8px;'>")
                                .append(sub.getCode())
                                .append("</td>")
                                .append("<td style='border:1px solid #ccc; padding:8px;'>")
                                .append(sub.getExternalUrl())
                                .append("</td>")
                                .append("</tr>");
                    }

                    html.append("</table>");
                }
            }

            //Footer
            html.append("<p style='margin-top:30px;'>")
                    .append("Regards,<br>")
                    .append("<b>Arridae Infosec Engineering Team</b>")
                    .append("</p>");

            html.append("<hr>");
            html.append("<p style='font-size:12px; color:#777;'>")
                    .append("This is an automated email. Please do not reply.")
                    .append("</p>");

            html.append("</body></html>");

            helper.setText(html.toString(), true);
            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send client onboarding email", e);
        }
    }

}