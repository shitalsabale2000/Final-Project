namespace EAgriTradeAPI.DTOs
{
    public class OrderDto
    {
        public int OrderId { get; set; }
        public int Quantity { get; set; }
        public decimal TotalAmount { get; set; }
        public string Status { get; set; } = string.Empty;
        public string PaymentStatus { get; set; } = string.Empty;
        public string? TransactionId { get; set; }
        public string? ShippingAddress { get; set; }
        public DateTime OrderDate { get; set; }
        public DateTime? DeliveryDate { get; set; }
        public int ProductId { get; set; }
        public string ProductName { get; set; } = string.Empty;
        public int BuyerId { get; set; }
        public string BuyerName { get; set; } = string.Empty;
    }

    public class CreateOrderDto
    {
        public int ProductId { get; set; }
        public int Quantity { get; set; }
        public string? ShippingAddress { get; set; }
        public int? BidId { get; set; }
    }

    public class UpdateOrderStatusDto
    {
        public string? Status { get; set; }
        public string? PaymentStatus { get; set; }
        public string? TransactionId { get; set; }
    }
}
