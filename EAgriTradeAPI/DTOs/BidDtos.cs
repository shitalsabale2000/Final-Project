namespace EAgriTradeAPI.DTOs
{
    public class BidDto
    {
        public int BidId { get; set; }
        public decimal BidAmount { get; set; }
        public int Quantity { get; set; }
        public string Status { get; set; } = string.Empty;
        public string? Message { get; set; }
        public DateTime CreatedAt { get; set; }
        public int ProductId { get; set; }
        public string ProductName { get; set; } = string.Empty;
        public int BuyerId { get; set; }
        public string BuyerName { get; set; } = string.Empty;
    }

    public class CreateBidDto
    {
        public int ProductId { get; set; }
        public decimal BidAmount { get; set; }
        public int Quantity { get; set; }
        public string? Message { get; set; }
    }

    public class UpdateBidStatusDto
    {
        public string Status { get; set; } = string.Empty; // Accepted, Rejected
    }
}
