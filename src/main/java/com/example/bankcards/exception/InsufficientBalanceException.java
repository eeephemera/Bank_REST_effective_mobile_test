package com.example.bankcards.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
    
    public InsufficientBalanceException(Long cardId, BigDecimal currentBalance, BigDecimal requiredAmount) {
        super(String.format("Insufficient balance on card %d. Current balance: %s, Required amount: %s", 
                cardId, currentBalance, requiredAmount));
    }
} 