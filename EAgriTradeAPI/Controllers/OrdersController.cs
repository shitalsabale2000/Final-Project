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
    public class OrdersController : ControllerBase
    {
        private readonly ApplicationDbContext _context;

        public OrdersController(ApplicationDbContext context)
        {
            _context = context;
        }

        // GET: api/Orders/buyer/my-orders
        [HttpGet("buyer/my-orders")]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<IEnumerable<OrderDto>>> GetBuyerOrders()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var orders = await _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer)
                .Where(o => o.BuyerId == userId)
                .Select(o => new OrderDto
                {
                    OrderId = o.OrderId,
                    Quantity = o.Quantity,
                    TotalAmount = o.TotalAmount,
                    Status = o.Status,
                    PaymentStatus = o.PaymentStatus,
                    TransactionId = o.TransactionId,
                    ShippingAddress = o.ShippingAddress,
                    OrderDate = o.OrderDate,
                    DeliveryDate = o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name
                })
                .OrderByDescending(o => o.OrderDate)
                .ToListAsync();

            return Ok(orders);
        }

        // GET: api/Orders/farmer/my-orders
        [HttpGet("farmer/my-orders")]
        [Authorize(Roles = "Farmer")]
        public async Task<ActionResult<IEnumerable<OrderDto>>> GetFarmerOrders()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var orders = await _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer)
                .Where(o => o.Product.FarmerId == userId)
                .Select(o => new OrderDto
                {
                    OrderId = o.OrderId,
                    Quantity = o.Quantity,
                    TotalAmount = o.TotalAmount,
                    Status = o.Status,
                    PaymentStatus = o.PaymentStatus,
                    TransactionId = o.TransactionId,
                    ShippingAddress = o.ShippingAddress,
                    OrderDate = o.OrderDate,
                    DeliveryDate = o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name
                })
                .OrderByDescending(o => o.OrderDate)
                .ToListAsync();

            return Ok(orders);
        }

        // GET: api/Orders/my-orders
        [HttpGet("my-orders")]
        public async Task<ActionResult<IEnumerable<OrderDto>>> GetMyOrders()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");
            var userRole = User.FindFirst(ClaimTypes.Role)?.Value;

            IQueryable<Order> query = _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer);

            if (userRole == "Buyer" || userRole == "Trader")
            {
                query = query.Where(o => o.BuyerId == userId);
            }
            else if (userRole == "Farmer")
            {
                query = query.Where(o => o.Product.FarmerId == userId);
            }

            var orders = await query
                .Select(o => new OrderDto
                {
                    OrderId = o.OrderId,
                    Quantity = o.Quantity,
                    TotalAmount = o.TotalAmount,
                    Status = o.Status,
                    PaymentStatus = o.PaymentStatus,
                    TransactionId = o.TransactionId,
                    ShippingAddress = o.ShippingAddress,
                    OrderDate = o.OrderDate,
                    DeliveryDate = o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name
                })
                .OrderByDescending(o => o.OrderDate)
                .ToListAsync();

            return Ok(orders);
        }

        // GET: api/Orders/5
        [HttpGet("{id}")]
        public async Task<ActionResult<OrderDto>> GetOrder(int id)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");
            var userRole = User.FindFirst(ClaimTypes.Role)?.Value;

            var order = await _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer)
                .Where(o => o.OrderId == id)
                .Select(o => new OrderDto
                {
                    OrderId = o.OrderId,
                    Quantity = o.Quantity,
                    TotalAmount = o.TotalAmount,
                    Status = o.Status,
                    PaymentStatus = o.PaymentStatus,
                    TransactionId = o.TransactionId,
                    ShippingAddress = o.ShippingAddress,
                    OrderDate = o.OrderDate,
                    DeliveryDate = o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name
                })
                .FirstOrDefaultAsync();

            if (order == null)
            {
                return NotFound(new { message = "Order not found" });
            }

            // Check authorization
            var dbOrder = await _context.Orders
                .Include(o => o.Product)
                .FirstOrDefaultAsync(o => o.OrderId == id);

            if (userRole == "Buyer")
            {
                if (order.BuyerId != userId)
                {
                    return Forbid();
                }
            }
            else if (userRole == "Farmer")
            {
                if (dbOrder!.Product.FarmerId != userId)
                {
                    return Forbid();
                }
            }

            return Ok(order);
        }

        // POST: api/Orders
        [HttpPost]
        [Authorize(Roles = "Buyer")]
        public async Task<ActionResult<OrderDto>> CreateOrder(CreateOrderDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var product = await _context.Products.FindAsync(dto.ProductId);
            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (!product.IsAvailable)
            {
                return BadRequest(new { message = "Product is not available" });
            }

            if (product.Quantity < dto.Quantity)
            {
                return BadRequest(new { message = "Insufficient product quantity" });
            }

            var totalAmount = product.Price * dto.Quantity;

            var order = new Order
            {
                ProductId = dto.ProductId,
                BuyerId = userId,
                Quantity = dto.Quantity,
                TotalAmount = totalAmount,
                ShippingAddress = dto.ShippingAddress,
                BidId = dto.BidId
            };

            _context.Orders.Add(order);

            // Update product quantity
            product.Quantity -= dto.Quantity;
            if (product.Quantity == 0)
            {
                product.IsAvailable = false;
            }

            await _context.SaveChangesAsync();

            var orderDto = await _context.Orders
                .Include(o => o.Product)
                .Include(o => o.Buyer)
                .Where(o => o.OrderId == order.OrderId)
                .Select(o => new OrderDto
                {
                    OrderId = o.OrderId,
                    Quantity = o.Quantity,
                    TotalAmount = o.TotalAmount,
                    Status = o.Status,
                    PaymentStatus = o.PaymentStatus,
                    TransactionId = o.TransactionId,
                    ShippingAddress = o.ShippingAddress,
                    OrderDate = o.OrderDate,
                    DeliveryDate = o.DeliveryDate,
                    ProductId = o.ProductId,
                    ProductName = o.Product.Name,
                    BuyerId = o.BuyerId,
                    BuyerName = o.Buyer.Name
                })
                .FirstOrDefaultAsync();

            return CreatedAtAction(nameof(GetOrder), new { id = order.OrderId }, orderDto);
        }

        // PUT: api/Orders/5/status
        [HttpPut("{id}/status")]
        public async Task<IActionResult> UpdateOrderStatus(int id, UpdateOrderStatusDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");
            var userRole = User.FindFirst(ClaimTypes.Role)?.Value;

            var order = await _context.Orders
                .Include(o => o.Product)
                .FirstOrDefaultAsync(o => o.OrderId == id);

            if (order == null)
            {
                return NotFound(new { message = "Order not found" });
            }

            // Check authorization - only farmers can update order status
            if (userRole == "Farmer")
            {
                if (order.Product.FarmerId != userId)
                {
                    return Forbid();
                }
            }
            else if (userRole != "Admin")
            {
                return Forbid();
            }

            if (dto.Status != null) order.Status = dto.Status;
            if (dto.PaymentStatus != null) order.PaymentStatus = dto.PaymentStatus;
            if (dto.TransactionId != null) order.TransactionId = dto.TransactionId;

            order.UpdatedAt = DateTime.UtcNow;

            if (order.Status == "Delivered")
            {
                order.DeliveryDate = DateTime.UtcNow;
            }

            await _context.SaveChangesAsync();

            return Ok(new { message = "Order status updated successfully" });
        }
    }
}
