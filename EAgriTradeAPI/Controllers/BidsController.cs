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
    public class BidsController : ControllerBase
    {
        private readonly ApplicationDbContext _context;

        public BidsController(ApplicationDbContext context)
        {
            _context = context;
        }

        // GET: api/Bids/farmer/my-bids
        [HttpGet("farmer/my-bids")]
        [Authorize(Roles = "Farmer")]
        public async Task<ActionResult<IEnumerable<BidDto>>> GetFarmerBids()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var bids = await _context.Bids
                .Include(b => b.Product)
                .Include(b => b.Buyer)
                .Where(b => b.Product.FarmerId == userId)
                .Select(b => new BidDto
                {
                    BidId = b.BidId,
                    BidAmount = b.BidAmount,
                    Quantity = b.Quantity,
                    Status = b.Status,
                    Message = b.Message,
                    CreatedAt = b.CreatedAt,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    BuyerId = b.BuyerId,
                    BuyerName = b.Buyer.Name
                })
                .OrderByDescending(b => b.CreatedAt)
                .ToListAsync();

            return Ok(bids);
        }

        // GET: api/Bids/product/5
        [HttpGet("product/{productId}")]
        [Authorize(Roles = "Farmer")]
        public async Task<ActionResult<IEnumerable<BidDto>>> GetBidsForProduct(int productId)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var product = await _context.Products.FindAsync(productId);
            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (product.FarmerId != userId)
            {
                return Forbid();
            }

            var bids = await _context.Bids
                .Include(b => b.Product)
                .Include(b => b.Buyer)
                .Where(b => b.ProductId == productId)
                .Select(b => new BidDto
                {
                    BidId = b.BidId,
                    BidAmount = b.BidAmount,
                    Quantity = b.Quantity,
                    Status = b.Status,
                    Message = b.Message,
                    CreatedAt = b.CreatedAt,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    BuyerId = b.BuyerId,
                    BuyerName = b.Buyer.Name
                })
                .OrderByDescending(b => b.CreatedAt)
                .ToListAsync();

            return Ok(bids);
        }

        // GET: api/Bids/my-bids
        [HttpGet("my-bids")]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<IEnumerable<BidDto>>> GetMyBids()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var bids = await _context.Bids
                .Include(b => b.Product)
                .Include(b => b.Buyer)
                .Where(b => b.BuyerId == userId)
                .Select(b => new BidDto
                {
                    BidId = b.BidId,
                    BidAmount = b.BidAmount,
                    Quantity = b.Quantity,
                    Status = b.Status,
                    Message = b.Message,
                    CreatedAt = b.CreatedAt,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    BuyerId = b.BuyerId,
                    BuyerName = b.Buyer.Name
                })
                .OrderByDescending(b => b.CreatedAt)
                .ToListAsync();

            return Ok(bids);
        }

        // POST: api/Bids
        [HttpPost]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<BidDto>> CreateBid(CreateBidDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var product = await _context.Products.FindAsync(dto.ProductId);
            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (!product.IsAvailable)
            {
                return BadRequest(new { message = "Product is not available for bidding" });
            }

            var bid = new Bid
            {
                ProductId = dto.ProductId,
                BuyerId = userId,
                BidAmount = dto.BidAmount,
                Quantity = dto.Quantity,
                Message = dto.Message
            };

            _context.Bids.Add(bid);
            await _context.SaveChangesAsync();

            var bidDto = await _context.Bids
                .Include(b => b.Product)
                .Include(b => b.Buyer)
                .Where(b => b.BidId == bid.BidId)
                .Select(b => new BidDto
                {
                    BidId = b.BidId,
                    BidAmount = b.BidAmount,
                    Quantity = b.Quantity,
                    Status = b.Status,
                    Message = b.Message,
                    CreatedAt = b.CreatedAt,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    BuyerId = b.BuyerId,
                    BuyerName = b.Buyer.Name
                })
                .FirstOrDefaultAsync();

            return CreatedAtAction(nameof(GetMyBids), bidDto);
        }

        // PUT: api/Bids/5/status
        [HttpPut("{id}/status")]
        [Authorize(Roles = "Farmer")]
        public async Task<IActionResult> UpdateBidStatus(int id, UpdateBidStatusDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var bid = await _context.Bids
                .Include(b => b.Product)
                .FirstOrDefaultAsync(b => b.BidId == id);

            if (bid == null)
            {
                return NotFound(new { message = "Bid not found" });
            }

            if (bid.Product.FarmerId != userId)
            {
                return Forbid();
            }

            if (dto.Status != "Accepted" && dto.Status != "Rejected")
            {
                return BadRequest(new { message = "Status must be Accepted or Rejected" });
            }

            bid.Status = dto.Status;
            bid.UpdatedAt = DateTime.UtcNow;

            // Note: Order will be created after buyer completes payment
            await _context.SaveChangesAsync();

            return Ok(new { message = $"Bid {dto.Status.ToLower()} successfully" + (dto.Status == "Accepted" ? ". Buyer can now proceed with payment" : "") });
        }
    }
}
