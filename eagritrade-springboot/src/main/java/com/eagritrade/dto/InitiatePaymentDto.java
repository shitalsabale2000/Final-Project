package com.eagritrade.dto;

public class InitiatePaymentDto {
    private Long bidId;
    private Long productId;
    private Integer quantity;

    public InitiatePaymentDto() {}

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
}
