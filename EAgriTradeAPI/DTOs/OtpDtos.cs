using System.ComponentModel.DataAnnotations;

namespace EAgriTradeAPI.DTOs
{
    public class SendOtpDto
    {
        [Required]
        [EmailAddress]
        public string Email { get; set; } = string.Empty;
    }

    public class VerifyOtpDto
    {
        [Required]
        [EmailAddress]
        public string Email { get; set; } = string.Empty;

        [Required]
        public string OtpCode { get; set; } = string.Empty;

        [Required]
        public string Password { get; set; } = string.Empty;
    }
}
