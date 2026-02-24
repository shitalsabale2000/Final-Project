using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EAgriTradeAPI.Data;
using EAgriTradeAPI.DTOs;
using EAgriTradeAPI.Models;
using EAgriTradeAPI.Services;
using System;
using System.Linq;

namespace EAgriTradeAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AuthController : ControllerBase
    {
        private readonly ApplicationDbContext _context;
        private readonly ITokenService _tokenService;
        private readonly IEmailService _emailService;

        public AuthController(ApplicationDbContext context, ITokenService tokenService, IEmailService emailService)
        {
            _context = context;
            _tokenService = tokenService;
            _emailService = emailService;
        }

        [HttpPost("register")]
        public async Task<ActionResult<AuthResponseDto>> Register(RegisterDto dto)
        {
            // Check if user already exists
            if (await _context.Users.AnyAsync(u => u.Email == dto.Email))
            {
                return BadRequest(new { message = "User with this email already exists" });
            }

            // Validate role (change by sj) **** if
            if (dto.Role != "Farmer" && dto.Role != "Buyer" && dto.Role != "Admin")
            {
                
                return BadRequest(new { message = "Invalid role. Must be Farmer or Buyer" });
            }

            // Create new user
            var user = new User
            {
                Name = dto.Name,
                Email = dto.Email,
                PasswordHash = BCrypt.Net.BCrypt.HashPassword(dto.Password),
                Role = dto.Role,
                Phone = dto.Phone,
                Address = dto.Address
            };

            _context.Users.Add(user);
            await _context.SaveChangesAsync();

            // Generate token
            var token = _tokenService.GenerateToken(user);

            return Ok(new AuthResponseDto
            {
                UserId = user.UserId,
                Name = user.Name,
                Email = user.Email,
                Role = user.Role,
                Token = token
            });
        }

        [HttpPost("login")]
        public async Task<ActionResult<AuthResponseDto>> Login(LoginDto dto)
        {
            var user = await _context.Users.FirstOrDefaultAsync(u => u.Email == dto.Email);

            if (user == null || !BCrypt.Net.BCrypt.Verify(dto.Password, user.PasswordHash))
            {
                return Unauthorized(new { message = "Invalid email or password" });
            }

            if (!user.IsActive)
            {
                return Unauthorized(new { message = "Account is deactivated" });
            }

            // Generate token
            var token = _tokenService.GenerateToken(user);

            return Ok(new AuthResponseDto
            {
                UserId = user.UserId,
                Name = user.Name,
                Email = user.Email,
                Role = user.Role,
                Token = token
            });
        }

        // POST: api/Auth/send-otp
        [HttpPost("send-otp")]
        public async Task<ActionResult> SendOtp(SendOtpDto dto)
        {
            // Check if user exists
            var user = await _context.Users.FirstOrDefaultAsync(u => u.Email == dto.Email);
            
            if (user == null)
            {
                return NotFound(new { message = "User with this email does not exist" });
            }

            if (!user.IsActive)
            {
                return BadRequest(new { message = "Account is deactivated" });
            }

            // Generate 6-digit OTP
            var random = new Random();
            var otpCode = random.Next(100000, 999999).ToString();

            // Delete any existing unused OTPs for this email
            var existingOtps = _context.EmailOtps.Where(o => o.Email == dto.Email && !o.IsUsed);
            _context.EmailOtps.RemoveRange(existingOtps);

            // Save OTP to database
            var emailOtp = new EmailOtp
            {
                Email = dto.Email,
                OtpCode = otpCode,
                CreatedAt = DateTime.UtcNow,
                ExpiresAt = DateTime.UtcNow.AddMinutes(5),
                Purpose = "Login"
            };

            _context.EmailOtps.Add(emailOtp);
            await _context.SaveChangesAsync();

            // Send OTP via email
            try
            {
                await _emailService.SendOtpEmailAsync(dto.Email, otpCode, user.Name);
                return Ok(new { message = "OTP sent successfully to your email" });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { message = "Failed to send OTP email", error = ex.Message });
            }
        }

        // POST: api/Auth/verify-otp
        [HttpPost("verify-otp")]
        public async Task<ActionResult<AuthResponseDto>> VerifyOtp(VerifyOtpDto dto)
        {
            // Find the OTP
            var otp = await _context.EmailOtps
                .Where(o => o.Email == dto.Email && o.OtpCode == dto.OtpCode && !o.IsUsed)
                .OrderByDescending(o => o.CreatedAt)
                .FirstOrDefaultAsync();

            if (otp == null)
            {
                return BadRequest(new { message = "Invalid OTP" });
            }

            if (otp.ExpiresAt < DateTime.UtcNow)
            {
                return BadRequest(new { message = "OTP has expired. Please request a new one" });
            }

            // Verify password
            var user = await _context.Users.FirstOrDefaultAsync(u => u.Email == dto.Email);
            
            if (user == null || !BCrypt.Net.BCrypt.Verify(dto.Password, user.PasswordHash))
            {
                return Unauthorized(new { message = "Invalid password" });
            }

            if (!user.IsActive)
            {
                return Unauthorized(new { message = "Account is deactivated" });
            }

            // Mark OTP as used
            otp.IsUsed = true;
            otp.UsedAt = DateTime.UtcNow;
            await _context.SaveChangesAsync();

            // Generate token
            var token = _tokenService.GenerateToken(user);

            return Ok(new AuthResponseDto
            {
                UserId = user.UserId,
                Name = user.Name,
                Email = user.Email,
                Role = user.Role,
                Token = token
            });
        }
    }
}
