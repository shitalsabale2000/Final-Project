using System.Threading.Tasks;

namespace EAgriTradeAPI.Services
{
    public interface IEmailService
    {
        Task SendOtpEmailAsync(string toEmail, string otpCode, string userName);
        Task SendOrderConfirmationAsync(string toEmail, string userName, string orderDetails);
        Task SendBidAcceptedEmailAsync(string toEmail, string userName, string productName);
    }
}
