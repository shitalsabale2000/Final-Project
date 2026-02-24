package com.eagritrade.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDto {
    private Long userId;
    private String name;
    private String email;
    private String role;
    private String token;

    // Explicit constructor for compatibility  
   
}
