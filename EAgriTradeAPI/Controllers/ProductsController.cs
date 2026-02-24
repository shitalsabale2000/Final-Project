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
    public class ProductsController : ControllerBase
    {
        private readonly ApplicationDbContext _context;

        public ProductsController(ApplicationDbContext context)
        {
            _context = context;
        }

        // GET: api/Products
        [HttpGet]
        [AllowAnonymous]
        public async Task<ActionResult<IEnumerable<ProductDto>>> GetProducts()
        {
            var products = await _context.Products
                .Include(p => p.Farmer)
                .Where(p => p.IsAvailable)
                .Select(p => new ProductDto
                {
                    ProductId = p.ProductId,
                    Name = p.Name,
                    Description = p.Description,
                    Category = p.Category,
                    Price = p.Price,
                    Quantity = p.Quantity,
                    Unit = p.Unit,
                    IsAvailable = p.IsAvailable,
                    ImageUrl = p.ImageUrl,
                    FarmerId = p.FarmerId,
                    FarmerName = p.Farmer.Name
                })
                .ToListAsync();

            return Ok(products);
        }

        // GET: api/Products/5
        [HttpGet("{id}")]
        [AllowAnonymous]
        public async Task<ActionResult<ProductDto>> GetProduct(int id)
        {
            var product = await _context.Products
                .Include(p => p.Farmer)
                .Where(p => p.ProductId == id)
                .Select(p => new ProductDto
                {
                    ProductId = p.ProductId,
                    Name = p.Name,
                    Description = p.Description,
                    Category = p.Category,
                    Price = p.Price,
                    Quantity = p.Quantity,
                    Unit = p.Unit,
                    IsAvailable = p.IsAvailable,
                    ImageUrl = p.ImageUrl,
                    FarmerId = p.FarmerId,
                    FarmerName = p.Farmer.Name
                })
                .FirstOrDefaultAsync();

            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            return Ok(product);
        }

        // GET: api/Products/farmer/my-products
        [HttpGet("farmer/my-products")]
        [Authorize(Roles = "Farmer")]
        public async Task<ActionResult<IEnumerable<ProductDto>>> GetMyProducts()
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var products = await _context.Products
                .Include(p => p.Farmer)
                .Where(p => p.FarmerId == userId)
                .Select(p => new ProductDto
                {
                    ProductId = p.ProductId,
                    Name = p.Name,
                    Description = p.Description,
                    Category = p.Category,
                    Price = p.Price,
                    Quantity = p.Quantity,
                    Unit = p.Unit,
                    IsAvailable = p.IsAvailable,
                    ImageUrl = p.ImageUrl,
                    FarmerId = p.FarmerId,
                    FarmerName = p.Farmer.Name
                })
                .ToListAsync();

            return Ok(products);
        }

        // GET: api/Products/farmer/5
        [HttpGet("farmer/{farmerId}")]
        [AllowAnonymous]
        public async Task<ActionResult<IEnumerable<ProductDto>>> GetProductsByFarmer(int farmerId)
        {
            var products = await _context.Products
                .Include(p => p.Farmer)
                .Where(p => p.FarmerId == farmerId && p.IsAvailable)
                .Select(p => new ProductDto
                {
                    ProductId = p.ProductId,
                    Name = p.Name,
                    Description = p.Description,
                    Category = p.Category,
                    Price = p.Price,
                    Quantity = p.Quantity,
                    Unit = p.Unit,
                    IsAvailable = p.IsAvailable,
                    ImageUrl = p.ImageUrl,
                    FarmerId = p.FarmerId,
                    FarmerName = p.Farmer.Name
                })
                .ToListAsync();

            return Ok(products);
        }

        // POST: api/Products
        [HttpPost]
        [Authorize(Roles = "Farmer")]
        public async Task<ActionResult<ProductDto>> CreateProduct(CreateProductDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var product = new Product
            {
                Name = dto.Name,
                Description = dto.Description,
                Category = dto.Category,
                Price = dto.Price,
                Quantity = dto.Quantity,
                Unit = dto.Unit,
                ImageUrl = dto.ImageUrl,
                FarmerId = userId
            };

            _context.Products.Add(product);
            await _context.SaveChangesAsync();

            var productDto = new ProductDto
            {
                ProductId = product.ProductId,
                Name = product.Name,
                Description = product.Description,
                Category = product.Category,
                Price = product.Price,
                Quantity = product.Quantity,
                Unit = product.Unit,
                IsAvailable = product.IsAvailable,
                ImageUrl = product.ImageUrl,
                FarmerId = product.FarmerId,
                FarmerName = User.FindFirst(ClaimTypes.Name)?.Value ?? ""
            };

            return CreatedAtAction(nameof(GetProduct), new { id = product.ProductId }, productDto);
        }

        // PUT: api/Products/5
        [HttpPut("{id}")]
        [Authorize(Roles = "Farmer")]
        public async Task<IActionResult> UpdateProduct(int id, UpdateProductDto dto)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");

            var product = await _context.Products.FindAsync(id);

            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (product.FarmerId != userId)
            {
                return Forbid();
            }

            if (dto.Name != null) product.Name = dto.Name;
            if (dto.Description != null) product.Description = dto.Description;
            if (dto.Category != null) product.Category = dto.Category;
            if (dto.Price.HasValue) product.Price = dto.Price.Value;
            if (dto.Quantity.HasValue) product.Quantity = dto.Quantity.Value;
            if (dto.Unit != null) product.Unit = dto.Unit;
            if (dto.IsAvailable.HasValue) product.IsAvailable = dto.IsAvailable.Value;
            if (dto.ImageUrl != null) product.ImageUrl = dto.ImageUrl;

            product.UpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();

            return Ok(new { message = "Product updated successfully" });
        }

        // DELETE: api/Products/5
        [HttpDelete("{id}")]
        [Authorize(Roles = "Farmer,Admin")]
        public async Task<IActionResult> DeleteProduct(int id)
        {
            var userId = int.Parse(User.FindFirst(ClaimTypes.NameIdentifier)?.Value ?? "0");
            var userRole = User.FindFirst(ClaimTypes.Role)?.Value;

            var product = await _context.Products.FindAsync(id);

            if (product == null)
            {
                return NotFound(new { message = "Product not found" });
            }

            if (userRole == "Farmer" && product.FarmerId != userId)
            {
                return Forbid();
            }

            if (userRole != "Admin" && userRole != "Farmer")
            {
                return Forbid();
            }

            _context.Products.Remove(product);
            await _context.SaveChangesAsync();

            return Ok(new { message = "Product deleted successfully" });
        }
    }
}
