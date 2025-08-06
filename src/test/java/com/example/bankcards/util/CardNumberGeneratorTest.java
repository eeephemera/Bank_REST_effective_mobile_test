package com.example.bankcards.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardNumberGeneratorTest {

    @Test
    void testGenerateCardNumber() {
        String cardNumber = CardNumberGenerator.generateCardNumber();
        
        assertNotNull(cardNumber);
        assertEquals(16, cardNumber.length());
        assertTrue(CardNumberGenerator.isValidCardNumber(cardNumber));
    }

    @Test
    void testIsValidCardNumber() {
        // Валидный номер карты (Luhn algorithm)
        assertTrue(CardNumberGenerator.isValidCardNumber("4532015112830366"));
        
        // Невалидный номер карты
        assertFalse(CardNumberGenerator.isValidCardNumber("4532015112830367"));
        
        // Слишком короткий номер
        assertFalse(CardNumberGenerator.isValidCardNumber("123456789"));
        
        // Слишком длинный номер
        assertFalse(CardNumberGenerator.isValidCardNumber("12345678901234567890"));
        
        // Null
        assertFalse(CardNumberGenerator.isValidCardNumber(null));
        
        // Пустая строка
        assertFalse(CardNumberGenerator.isValidCardNumber(""));
    }

    @Test
    void testGenerateMultipleCardNumbers() {
        String card1 = CardNumberGenerator.generateCardNumber();
        String card2 = CardNumberGenerator.generateCardNumber();
        
        assertNotEquals(card1, card2);
        assertTrue(CardNumberGenerator.isValidCardNumber(card1));
        assertTrue(CardNumberGenerator.isValidCardNumber(card2));
    }
} 