using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EAgriTradeAPI.Data;
using EAgriTradeAPI.DTOs;
using EAgriTradeAPI.Models;

namespace EAgriTradeAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize(Roles = "Admin")]
    public class AdminController : ControllerBase
    {
        private readonly ApplicationDbContext _context;

        public AdminController(ApplicationDbContext context)
        {
            _context = context;
        }

        // ===== USER MANAGEMENT =====
        
        // GET: api/Admin/users
        [HttpGet("users")]
        public async Task<ActionResult<IEnumerable<object>>> GetAllUsers()
        {
            var users = await _context.Users
                .Select(u => new
                {
                    u.UserId,
                    u.Name,
                    u.Email,
                    u.Phone,
                    u.Address,
                    u.Role,
                    u.IsActive,
                    u.CreatedAt
                })
                .ToListAsync();

            return Ok(users);
        }

        // PUT: api/Admin/users/5
        [HttpPut("users/{id}")]
        public async Task<IActionResult> UpdateUser(int id, UpdateUserDto dto)
        {
            var user = await _context.Users.FindAsync(id);

            if (user == null)
            {
                return NotFound(new { message = "User not found" });
            }

            if (dto.Name != null) user.Name = dto.Name;
            if (dto.Email != null) user.Email = dto.Email;
            if (dto.Phone != null) user.Phone = dto.Phone;
            if (dto.Address != null) user.Address = dto.Address;
            if (dto.Role != null) user.Role = dto.Role;
            if (dto.IsActive.HasValue) user.IsActive = dto.IsActive.Value;

            user.UpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();

            return Ok(new { message = "User updated successfully" });
        }

        // DELETE: api/Admin/users/5
        [HttpDelete("users/{id}")]
        public async Task<IActionResult> DeleteUser(int id)
        {
            var user = await _context.Users.FindAsync(id);

            if (user == null)
            {
                return NotFound(new { message = "User not found" });
            }

            if (user.Role == "Admin")
            {
                return BadRequest(new { message = "Cannot delete admin users" });
            }

            _context.Users.Remove(user);
            await _context.SaveChangesAsync();

            return Ok(new { message = "User deleted successfully" });
        }

        // ===== ORDER MANAGEMENT =====
        
        // GET: api/Admin/orders
        [HttpGet("orders")]
        public async Task<ActionResult<IEnumerable<object>>> GetAllOrders()
        {
            var orders = await _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer)
                .Select(o => new
                {
                    o.OrderId,
                    o.Quantity,
                    o.TotalAmount,
                    o.Status,
                    o.PaymentStatus,
                    o.OrderDate,
                    o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name,
                    BuyerEmail = o.Buyer.Email,
                    FarmerId = o.Product.FarmerId,
                    FarmerName = o.Product.Farmer.Name
                })
                .OrderByDescending(o => o.OrderDate)
                .ToListAsync();

            return Ok(orders);
        }

        // PUT: api/Admin/orders/5
        [HttpPut("orders/{id}")]
        public async Task<IActionResult> UpdateOrder(int id, UpdateOrderStatusDto dto)
        {
            var order = await _context.Orders.FindAsync(id);

            if (order == null)
            {
                return NotFound(new { message = "Order not found" });
            }

            order.Status = dto.Status;
            
            if (dto.Status == "Delivered")
            {
                order.DeliveryDate = DateTime.UtcNow;
            }

            order.UpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();

            return Ok(new { message = "Order updated successfully" });
        }

        // DELETE: api/Admin/orders/5
        [HttpDelete("orders/{id}")]
        public async Task<IActionResult> DeleteOrder(int id)
        {
            var order = await _context.Orders.FindAsync(id);

            if (order == null)
            {
                return NotFound(new { message = "Order not found" });
            }

            _context.Orders.Remove(order);
            await _context.SaveChangesAsync();

            return Ok(new { message = "Order deleted successfully" });
        }

        // ===== BID MANAGEMENT =====
        
        // GET: api/Admin/bids
        [HttpGet("bids")]
        public async Task<ActionResult<IEnumerable<object>>> GetAllBids()
        {
            var bids = await _context.Bids
                .Include(b => b.Product)
                .Include(b => b.Buyer)
                .Select(b => new
                {
                    b.BidId,
                    b.BidAmount,
                    b.Quantity,
                    b.Status,
                    b.Message,
                    b.CreatedAt,
                    ProductId = b.ProductId,
                    ProductName = b.Product.Name,
                    BuyerId = b.BuyerId,
                    BuyerName = b.Buyer.Name,
                    BuyerEmail = b.Buyer.Email,
                    FarmerId = b.Product.FarmerId,
                    FarmerName = b.Product.Farmer.Name
                })
                .OrderByDescending(b => b.CreatedAt)
                .ToListAsync();

            return Ok(bids);
        }

        // PUT: api/Admin/bids/5
        [HttpPut("bids/{id}")]
        public async Task<IActionResult> UpdateBid(int id, UpdateBidStatusDto dto)
        {
            var bid = await _context.Bids.FindAsync(id);

            if (bid == null)
            {
                return NotFound(new { message = "Bid not found" });
            }

            bid.Status = dto.Status;
            bid.UpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();

            return Ok(new { message = "Bid updated successfully" });
        }

        // DELETE: api/Admin/bids/5
        [HttpDelete("bids/{id}")]
        public async Task<IActionResult> DeleteBid(int id)
        {
            var bid = await _context.Bids.FindAsync(id);

            if (bid == null)
            {
                return NotFound(new { message = "Bid not found" });
            }

            _context.Bids.Remove(bid);
            await _context.SaveChangesAsync();

            return Ok(new { message = "Bid deleted successfully" });
        }

        // ===== PRODUCT MANAGEMENT =====
        
        // GET: api/Admin/products
        [HttpGet("products")]
        public async Task<ActionResult<IEnumerable<object>>> GetAllProducts()
        {
            var products = await _context.Products
                .Include(p => p.Farmer)
                .Select(p => new
                {
                    p.ProductId,
                    p.Name,
                    p.Description,
                    p.Category,
                    p.Price,
                    p.Quantity,
                    p.Unit,
                    p.IsAvailable,
                    p.ImageUrl,
                    p.CreatedAt,
                    p.UpdatedAt,
                    FarmerId = p.FarmerId,
                    FarmerName = p.Farmer.Name,
                    FarmerEmail = p.Farmer.Email
                })
                .OrderByDescending(p => p.CreatedAt)
                .ToListAsync();

            return Ok(products);
        }

        // PUT: api/Admin/products/5
        [HttpPut("products/{id}")]
        public async Task<IActionResult> UpdateProduct(int id, UpdateProductDto dto)
        {
            var product = await _context.Products.FindAsync(id);

            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (!string.IsNullOrEmpty(dto.Name)) product.Name = dto.Name;
            if (!string.IsNullOrEmpty(dto.Description)) product.Description = dto.Description;
            if (!string.IsNullOrEmpty(dto.Category)) product.Category = dto.Category;
            if (dto.Price.HasValue) product.Price = dto.Price.Value;
            if (dto.Quantity.HasValue) product.Quantity = dto.Quantity.Value;
            if (!string.IsNullOrEmpty(dto.Unit)) product.Unit = dto.Unit;
            if (dto.IsAvailable.HasValue) product.IsAvailable = dto.IsAvailable.Value;
            if (!string.IsNullOrEmpty(dto.ImageUrl)) product.ImageUrl = dto.ImageUrl;

            product.UpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();

            return Ok(new { message = "Product updated successfully" });
        }

        // DELETE: api/Admin/products/5
        [HttpDelete("products/{id}")]
        public async Task<IActionResult> DeleteProduct(int id)
        {
            var product = await _context.Products.FindAsync(id);

            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            _context.Products.Remove(product);
            await _context.SaveChangesAsync();

            return Ok(new { message = "Product deleted successfully" });
        }

        // ===== STATISTICS =====
        
        // GET: api/Admin/statistics
        [HttpGet("statistics")]
        public async Task<ActionResult<object>> GetStatistics()
        {
            var stats = new
            {
                TotalUsers = await _context.Users.CountAsync(),
                TotalFarmers = await _context.Users.CountAsync(u => u.Role == "Farmer"),
                TotalBuyers = await _context.Users.CountAsync(u => u.Role == "Buyer"),
                TotalProducts = await _context.Products.CountAsync(),
                TotalOrders = await _context.Orders.CountAsync(),
                TotalBids = await _context.Bids.CountAsync(),
                PendingBids = await _context.Bids.CountAsync(b => b.Status == "Pending"),
                ActiveOrders = await _context.Orders.CountAsync(o => o.Status != "Delivered" && o.Status != "Cancelled")
            };

            return Ok(stats);
        }
    }
}
