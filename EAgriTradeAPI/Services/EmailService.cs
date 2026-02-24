using System;
using System.Net;
using System.Net.Mail;
using System.Threading.Tasks;
using Microsoft.Extensions.Configuration;

namespace EAgriTradeAPI.Services
{
    public class EmailService : IEmailService
    {
        private readonly IConfiguration _configuration;
        private readonly string _fromEmail;
        private readonly string _fromName;
        private readonly string _smtpHost;
        private readonly int _smtpPort;
        private readonly string _smtpUsername;
        private readonly string _smtpPassword;

        public EmailService(IConfiguration configuration)
        {
            _configuration = configuration;
            _fromEmail = _configuration["EmailSettings:FromEmail"] ?? "";
            _fromName = _configuration["EmailSettings:FromName"] ?? "E-AgriTrade";
            _smtpHost = _configuration["EmailSettings:SmtpHost"] ?? "smtp.gmail.com";
            _smtpPort = int.Parse(_configuration["EmailSettings:SmtpPort"] ?? "587");
            _smtpUsername = _configuration["EmailSettings:SmtpUsername"] ?? "";
            _smtpPassword = _configuration["EmailSettings:SmtpPassword"] ?? "";
        }

        public async Task SendOtpEmailAsync(string toEmail, string otpCode, string userName)
        {
            var subject = "Your E-AgriTrade Login OTP";
            var body = $@"
                <html>
                <body style='font-family: Arial, sans-serif;'>
                    <div style='max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5;'>
                        <div style='background-color: white; padding: 30px; border-radius: 10px;'>
                            <h2 style='color: #4CAF50;'>E-AgriTrade</h2>
                            <h3>Hello {userName},</h3>
                            <p>Your OTP for login verification is:</p>
                            <div style='background-color: #4CAF50; color: white; padding: 15px; text-align: center; font-size: 32px; font-weight: bold; letter-spacing: 5px; border-radius: 5px; margin: 20px 0;'>
                                {otpCode}
                            </div>
                            <p style='color: #666;'>This OTP is valid for 5 minutes only.</p>
                            <p style='color: #666;'>If you didn't request this OTP, please ignore this email.</p>
                            <hr style='margin: 30px 0; border: none; border-top: 1px solid #ddd;'>
                            <p style='color: #999; font-size: 12px;'>© 2026 E-AgriTrade. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
            ";

            await SendEmailAsync(toEmail, subject, body);
        }

        public async Task SendOrderConfirmationAsync(string toEmail, string userName, string orderDetails)
        {
            var subject = "Order Confirmation - E-AgriTrade";
            var body = $@"
                <html>
                <body style='font-family: Arial, sans-serif;'>
                    <div style='max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5;'>
                        <div style='background-color: white; padding: 30px; border-radius: 10px;'>
                            <h2 style='color: #4CAF50;'>E-AgriTrade</h2>
                            <h3>Hello {userName},</h3>
                            <p>Your order has been confirmed successfully!</p>
                            <div style='background-color: #f9f9f9; padding: 15px; border-left: 4px solid #4CAF50; margin: 20px 0;'>
                                {orderDetails}
                            </div>
                            <p>Thank you for shopping with E-AgriTrade!</p>
                            <hr style='margin: 30px 0; border: none; border-top: 1px solid #ddd;'>
                            <p style='color: #999; font-size: 12px;'>© 2026 E-AgriTrade. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
            ";

            await SendEmailAsync(toEmail, subject, body);
        }

        public async Task SendBidAcceptedEmailAsync(string toEmail, string userName, string productName)
        {
            var subject = "Your Bid Has Been Accepted - E-AgriTrade";
            var body = $@"
                <html>
                <body style='font-family: Arial, sans-serif;'>
                    <div style='max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5;'>
                        <div style='background-color: white; padding: 30px; border-radius: 10px;'>
                            <h2 style='color: #4CAF50;'>E-AgriTrade</h2>
                            <h3>Hello {userName},</h3>
                            <p>Great news! Your bid for <strong>{productName}</strong> has been accepted by the farmer.</p>
                            <p style='background-color: #fff3cd; padding: 15px; border-left: 4px solid #ffc107; margin: 20px 0;'>
                                ⚠️ Please complete the payment to confirm your order.
                            </p>
                            <p>Login to your account to proceed with payment.</p>
                            <hr style='margin: 30px 0; border: none; border-top: 1px solid #ddd;'>
                            <p style='color: #999; font-size: 12px;'>© 2026 E-AgriTrade. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
            ";

            await SendEmailAsync(toEmail, subject, body);
        }

        private async Task SendEmailAsync(string toEmail, string subject, string htmlBody)
        {
            try
            {
                using (var message = new MailMessage())
                {
                    message.From = new MailAddress(_fromEmail, _fromName);
                    message.To.Add(new MailAddress(toEmail));
                    message.Subject = subject;
                    message.Body = htmlBody;
                    message.IsBodyHtml = true;

                    using (var smtpClient = new SmtpClient(_smtpHost, _smtpPort))
                    {
                        smtpClient.EnableSsl = true;
                        smtpClient.UseDefaultCredentials = false;
                        smtpClient.Credentials = new NetworkCredential(_smtpUsername, _smtpPassword);
                        smtpClient.DeliveryMethod = SmtpDeliveryMethod.Network;

                        await smtpClient.SendMailAsync(message);
                    }
                }
            }
            catch (Exception ex)
            {
                // Log the error (in production, use proper logging)
                Console.WriteLine($"Email sending failed: {ex.Message}");
                throw;
            }
        }
    }
}
