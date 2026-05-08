package com.mohak.project.server.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtp(String to, String otp) {
        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject("🔐 Verify Your HomeBites Account");
            helper.setFrom("HomeBites <homebites602@gmail.com>");

            String htmlContent = """
                <div style="font-family: Arial, sans-serif; background: #f5f7fb; padding: 30px;">
                    <div style="max-width: 500px; margin: auto; background: #ffffff; border-radius: 10px; overflow: hidden;">
                        <div style="background: #ff6f00; color: white; padding: 20px; text-align: center;">
                            <h1>🍽️ HomeBites</h1>
                            <p>Email Verification</p>
                        </div>
                        <div style="padding: 25px; text-align: center;">
                            <h2>Your OTP Code</h2>
                            <p style="font-size: 14px; color: #555;">
                                Use the OTP below to verify your email address:
                            </p>

                            <div style="font-size: 28px; letter-spacing: 6px; font-weight: bold; margin: 20px 0; color: #ff6f00;">
                                %s
                            </div>

                            <p style="font-size: 13px; color: #777;">
                                This OTP is valid for <b>10 minutes</b>.  
                                If you didn’t request this, please ignore this email.
                            </p>

                            <hr style="margin: 20px 0;" />

                            <p style="font-size: 12px; color: #aaa;">
                                © 2026 HomeBites · All rights reserved
                            </p>
                        </div>
                    </div>
                </div>
            """.formatted(otp);

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send OTP email");
        }
    }
}