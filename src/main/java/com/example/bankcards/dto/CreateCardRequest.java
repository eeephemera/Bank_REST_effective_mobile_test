package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class CreateCardRequest {
    
    @NotBlank(message = "Card holder is required")
    private String cardHolder;
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;
    
    @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be exactly 16 digits")
    private String cardNumber; // Optional, will be generated if not provided
    
    public CreateCardRequest() {}
    
    public CreateCardRequest(String cardHolder, Long userId, LocalDate expiryDate) {
        this.cardHolder = cardHolder;
        this.userId = userId;
        this.expiryDate = expiryDate;
    }
    
    public CreateCardRequest(String cardHolder, Long userId, LocalDate expiryDate, String cardNumber) {
        this.cardHolder = cardHolder;
        this.userId = userId;
        this.expiryDate = expiryDate;
        this.cardNumber = cardNumber;
    }
    
    public String getCardHolder() {
        return cardHolder;
    }
    
    public void setCardHolder(String cardHolder) {
        this.cardHolder = cardHolder;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public String getCardNumber() {
        return cardNumber;
    }
    
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
} 