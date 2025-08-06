package com.example.bankcards.exception;

import com.example.bankcards.entity.BankCard;

public class InvalidCardStatusException extends RuntimeException {
    
    public InvalidCardStatusException(String message) {
        super(message);
    }
    
    public InvalidCardStatusException(Long cardId, BankCard.CardStatus currentStatus, String operation) {
        super(String.format("Cannot perform %s on card %d with status %s", operation, cardId, currentStatus));
    }
    
    public InvalidCardStatusException(Long cardId, BankCard.CardStatus currentStatus, BankCard.CardStatus requiredStatus) {
        super(String.format("Card %d has status %s, but %s is required", cardId, currentStatus, requiredStatus));
    }
} 