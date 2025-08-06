package com.example.bankcards.util;

import java.util.Random;

public class CardNumberGenerator {
    
    private static final Random random = new Random();
    
    /**
     * Generates a valid 16-digit card number using Luhn algorithm
     */
    public static String generateCardNumber() {
        // Generate 15 random digits
        StringBuilder cardNumber = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            cardNumber.append(random.nextInt(10));
        }
        
        // Add check digit using Luhn algorithm
        int checkDigit = calculateLuhnCheckDigit(cardNumber.toString());
        cardNumber.append(checkDigit);
        
        return cardNumber.toString();
    }
    
    /**
     * Validates a card number using Luhn algorithm
     */
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return false;
        }
        
        // Remove any non-digit characters
        cardNumber = cardNumber.replaceAll("\\D", "");
        
        if (cardNumber.length() != 16) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        // Process from right to left
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return sum % 10 == 0;
    }
    
    /**
     * Calculates the check digit for a 15-digit number using Luhn algorithm
     */
    private static int calculateLuhnCheckDigit(String number) {
        int sum = 0;
        boolean alternate = false;
        
        // Process from right to left
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(number.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        // Calculate check digit
        int checkDigit = (10 - (sum % 10)) % 10;
        return checkDigit;
    }
} 