package com.eagritrade.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateBidStatusDto {
    @NotBlank
    private String status;

    public UpdateBidStatusDto() {}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
