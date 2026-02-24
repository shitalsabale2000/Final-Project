using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace EAgriTradeAPI.Models
{
    public class Product
    {
        [Key]
        public int ProductId { get; set; }

        [Required]
        [MaxLength(200)]
        public string Name { get; set; } = string.Empty;

        [MaxLength(1000)]
        public string? Description { get; set; }

        [Required]
        [MaxLength(50)]
        public string Category { get; set; } = string.Empty;

        [Required]
        [Column(TypeName = "decimal(10, 2)")]
        public decimal Price { get; set; }

        [Required]
        public int Quantity { get; set; }

        [MaxLength(50)]
        public string? Unit { get; set; } // kg, quintal, ton

        public bool IsAvailable { get; set; } = true;

        [MaxLength(255)]
        public string? ImageUrl { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        public DateTime? UpdatedAt { get; set; }

        [MaxLength(20)]
        public string SellerType { get; set; } = "Farmer"; // Farmer or Trader

        // Foreign Keys
        [Required]
        public int FarmerId { get; set; }

        [ForeignKey("FarmerId")]
        public User Farmer { get; set; } = null!;

        public int? TraderId { get; set; }

        [ForeignKey("TraderId")]
        public User? Trader { get; set; }

        // Navigation Properties
        public ICollection<Bid> Bids { get; set; } = new List<Bid>();
        public ICollection<Order> Orders { get; set; } = new List<Order>();
    }
}
