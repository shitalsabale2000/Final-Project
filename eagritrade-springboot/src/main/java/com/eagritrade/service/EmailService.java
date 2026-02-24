package com.eagritrade.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendOtpEmail(String toEmail, String otpCode, String userName) throws MessagingException {
        String subject = "Your E-AgriTrade Login OTP";
        String htmlBody = String.format("""
                <html>
                <body style='font-family: Arial, sans-serif;'>
                    <div style='max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5;'>
                        <div style='background-color: white; padding: 30px; border-radius: 10px;'>
                            <h2 style='color: #4CAF50;'>E-AgriTrade</h2>
                            <h3>Hello %s,</h3>
                            <p>Your OTP for login verification is:</p>
                            <div style='background-color: #4CAF50; color: white; padding: 15px; text-align: center; font-size: 32px; font-weight: bold; letter-spacing: 5px; border-radius: 5px; margin: 20px 0;'>
                                %s
                            </div>
                            <p style='color: #666;'>This OTP is valid for 5 minutes only.</p>
                            <p style='color: #666;'>If you didn't request this OTP, please ignore this email.</p>
                            <hr style='margin: 30px 0; border: none; border-top: 1px solid #ddd;'>
                            <p style='color: #999; font-size: 12px;'>© 2026 E-AgriTrade. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, userName, otpCode);
        
        sendEmail(toEmail, subject, htmlBody);
    }
    
    private void sendEmail(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        
        mailSender.send(message);
    }
}
