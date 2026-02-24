package com.eagritrade.dto;

import jakarta.validation.constraints.NotBlank;

public class CompletePaymentDto {
    private Long bidId;
    private Long productId;
    private Integer quantity;
    
    @NotBlank
    private String transactionId;
    
    @NotBlank
    private String shippingAddress;

    public CompletePaymentDto() {}

    public Long getBidId() {
        return bidId;
    }

    public void setBidId(Long bidId) {
        this.bidId = bidId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
}
