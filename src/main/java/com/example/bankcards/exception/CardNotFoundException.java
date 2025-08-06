package com.example.bankcards.exception;

public class CardNotFoundException extends RuntimeException {
    
    public CardNotFoundException(String message) {
        super(message);
    }
    
    public CardNotFoundException(Long cardId) {
        super("Card with ID " + cardId + " not found");
    }
    
    public CardNotFoundException(String cardNumber, String message) {
        super("Card with number " + cardNumber + " not found: " + message);
    }
} 