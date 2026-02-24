using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EAgriTradeAPI.Data;
using EAgriTradeAPI.DTOs;
using EAgriTradeAPI.Models;
using System.Security.Claims;

namespace EAgriTradeAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class PaymentController : ControllerBase
    {
        private readonly ApplicationDbContext _context;

        public PaymentController(ApplicationDbContext context)
        {
            _context = context;
        }

        // POST: api/Payment/initiate
        [HttpPost("initiate")]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<object>> InitiatePayment(InitiatePaymentDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            // Validate based on payment type
            if (dto.BidId.HasValue)
            {
                // Payment for accepted bid
                var bid = await _context.Bids
                    .Include(b => b.Product)
                    .FirstOrDefaultAsync(b => b.BidId == dto.BidId.Value);

                if (bid == null)
                {
                    return NotFound(new { message = "Bid not found" });
                }

                if (bid.BuyerId != userId)
                {
                    return Forbid();
                }

                if (bid.Status != "Accepted")
                {
                    return BadRequest(new { message = "Bid must be accepted before payment" });
                }

                // Check if order already exists for this bid
                var existingOrder = await _context.Orders
                    .FirstOrDefaultAsync(o => o.BidId == bid.BidId);

                if (existingOrder != null)
                {
                    return BadRequest(new { message = "Order already exists for this bid" });
                }

                return Ok(new
                {
                    PaymentId = Guid.NewGuid().ToString(),
                    Amount = bid.BidAmount * bid.Quantity,
                    ProductName = bid.Product.Name,
                    Quantity = bid.Quantity,
                    BidId = bid.BidId,
                    ProductId = bid.ProductId,
                    Message = "Payment initiated successfully"
                });
            }
            else if (dto.ProductId.HasValue)
            {
                // Direct order payment
                var product = await _context.Products.FindAsync(dto.ProductId.Value);

                if (product == null)
                {
                    return NotFound(new { message = "Product not found" });
                }

                if (!product.IsAvailable)
                {
                    return BadRequest(new { message = "Product is not available" });
                }

                if (dto.Quantity <= 0 || dto.Quantity > product.Quantity)
                {
                    return BadRequest(new { message = "Invalid quantity" });
                }

                return Ok(new
                {
                    PaymentId = Guid.NewGuid().ToString(),
                    Amount = product.Price * dto.Quantity,
                    ProductName = product.Name,
                    Quantity = dto.Quantity,
                    ProductId = product.ProductId,
                    Message = "Payment initiated successfully"
                });
            }
            else
            {
                return BadRequest(new { message = "Either BidId or ProductId must be provided" });
            }
        }

        // POST: api/Payment/complete
        [HttpPost("complete")]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<object>> CompletePayment(CompletePaymentDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            Order order;

            if (dto.BidId.HasValue)
            {
                // Complete payment for bid
                var bid = await _context.Bids
                    .Include(b => b.Product)
                    .FirstOrDefaultAsync(b => b.BidId == dto.BidId.Value);

                if (bid == null)
                {
                    return NotFound(new { message = "Bid not found" });
                }

                if (bid.BuyerId != userId)
                {
                    return Forbid();
                }

                if (bid.Status != "Accepted")
                {
                    return BadRequest(new { message = "Bid must be accepted" });
                }

                // Check if order already exists
                var existingOrder = await _context.Orders
                    .FirstOrDefaultAsync(o => o.BidId == bid.BidId);

                if (existingOrder != null)
                {
                    return BadRequest(new { message = "Order already exists for this bid" });
                }

                // Create order after successful payment
                order = new Order
                {
                    ProductId = bid.ProductId,
                    BuyerId = bid.BuyerId,
                    BidId = bid.BidId,
                    Quantity = bid.Quantity,
                    TotalAmount = bid.BidAmount * bid.Quantity,
                    Status = "Confirmed",
                    PaymentStatus = "Completed",
                    TransactionId = dto.TransactionId,
                    ShippingAddress = dto.ShippingAddress,
                    OrderDate = DateTime.UtcNow
                };

                _context.Orders.Add(order);
            }
            else if (dto.ProductId.HasValue)
            {
                // Complete payment for direct order
                var product = await _context.Products.FindAsync(dto.ProductId.Value);

                if (product == null)
                {
                    return NotFound(new { message = "Product not found" });
                }

                if (!product.IsAvailable)
                {
                    return BadRequest(new { message = "Product is not available" });
                }

                if (dto.Quantity <= 0 || dto.Quantity > product.Quantity)
                {
                    return BadRequest(new { message = "Invalid quantity" });
                }

                // Create order after successful payment
                order = new Order
                {
                    ProductId = product.ProductId,
                    BuyerId = userId,
                    Quantity = dto.Quantity,
                    TotalAmount = product.Price * dto.Quantity,
                    Status = "Confirmed",
                    PaymentStatus = "Completed",
                    TransactionId = dto.TransactionId,
                    ShippingAddress = dto.ShippingAddress,
                    OrderDate = DateTime.UtcNow
                };

                _context.Orders.Add(order);
            }
            else
            {
                return BadRequest(new { message = "Either BidId or ProductId must be provided" });
            }

            await _context.SaveChangesAsync();

            return Ok(new
            {
                OrderId = order.OrderId,
                TransactionId = order.TransactionId,
                Status = order.Status,
                PaymentStatus = order.PaymentStatus,
                Message = "Payment completed and order created successfully"
            });
        }

        // GET: api/Payment/pending-payments
        [HttpGet("pending-payments")]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<IEnumerable<object>>> GetPendingPayments()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            // Get accepted bids without orders (pending payment)
            var pendingBids = await _context.Bids
                .Include(b => b.Product)
                .Where(b => b.BuyerId == userId && b.Status == "Accepted")
                .Where(b => !_context.Orders.Any(o => o.BidId == b.BidId))
                .Select(b => new
                {
                    Type = "Bid",
                    BidId = b.BidId,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    Quantity = b.Quantity,
                    Amount = b.BidAmount * b.Quantity,
                    CreatedAt = b.CreatedAt,
                    Message = "Payment pending for accepted bid"
                })
                .ToListAsync();

            return Ok(pendingBids);
        }
    }
}
