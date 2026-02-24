namespace EAgriTradeAPI.DTOs
{
    public class InitiatePaymentDto
    {
        public int? BidId { get; set; }        // For bid payment
        public int? ProductId { get; set; }     // For direct order payment
        public int Quantity { get; set; }       // Required for direct orders
    }

    public class CompletePaymentDto
    {
        public int? BidId { get; set; }         // For bid payment
        public int? ProductId { get; set; }      // For direct order payment
        public int Quantity { get; set; }        // Required for direct orders
        public string TransactionId { get; set; } = string.Empty;
        public string ShippingAddress { get; set; } = string.Empty;
        public string? PaymentMethod { get; set; }  // Optional: UPI, Card, NetBanking, etc.
    }

    public class PendingPaymentDto
    {
        public string Type { get; set; } = string.Empty;  // "Bid" or "Direct"
        public int? BidId { get; set; }
        public int ProductId { get; set; }
        public string ProductName { get; set; } = string.Empty;
        public int Quantity { get; set; }
        public decimal Amount { get; set; }
        public DateTime CreatedAt { get; set; }
        public string Message { get; set; } = string.Empty;
    }
}
