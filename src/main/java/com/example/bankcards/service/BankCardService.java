package com.example.bankcards.service;

import com.example.bankcards.dto.BankCardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InvalidCardStatusException;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.util.CardNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BankCardService {
    
    private final BankCardRepository bankCardRepository;
    private final UserService userService;
    
    public BankCardService(BankCardRepository bankCardRepository, UserService userService) {
        this.bankCardRepository = bankCardRepository;
        this.userService = userService;
    }
    
    public BankCardDto createCard(CreateCardRequest request) {
        User user = userService.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.getUserId()));
        
        String cardNumber = request.getCardNumber();
        if (cardNumber == null || cardNumber.isEmpty()) {
            cardNumber = CardNumberGenerator.generateCardNumber();
        } else if (!CardNumberGenerator.isValidCardNumber(cardNumber)) {
            throw new RuntimeException("Invalid card number");
        }
        
        if (bankCardRepository.existsByCardNumber(cardNumber)) {
            throw new RuntimeException("Card number already exists: " + cardNumber);
        }
        
        BankCard card = new BankCard();
        card.setCardNumber(cardNumber);
        card.setCardHolder(request.getCardHolder());
        card.setExpiryDate(request.getExpiryDate());
        card.setUser(user);
        card.setStatus(BankCard.CardStatus.ACTIVE);
        
        BankCard savedCard = bankCardRepository.save(card);
        return new BankCardDto(savedCard);
    }
    
    public BankCardDto getCardById(Long cardId) {
        BankCard card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        // Check if user has access to this card
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!card.getUser().getUsername().equals(currentUsername) && 
            !SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        
        return new BankCardDto(card);
    }
    
    public Page<BankCardDto> getUserCards(Long userId, Pageable pageable) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Users can only see their own cards, admins can see all cards
        if (!currentUser.getId().equals(userId) && 
            !SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        
        Page<BankCard> cards = bankCardRepository.findByUserId(userId, pageable);
        return cards.map(BankCardDto::new);
    }
    
    public Page<BankCardDto> getAllCards(Pageable pageable) {
        // Only admins can see all cards
        if (!SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        
        Page<BankCard> cards = bankCardRepository.findAll(pageable);
        return cards.map(BankCardDto::new);
    }
    
    public BankCardDto blockCard(Long cardId) {
        BankCard card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        if (card.getStatus() != BankCard.CardStatus.ACTIVE) {
            throw new InvalidCardStatusException(cardId, card.getStatus(), "block");
        }
        
        card.setStatus(BankCard.CardStatus.BLOCKED);
        BankCard savedCard = bankCardRepository.save(card);
        return new BankCardDto(savedCard);
    }
    
    public BankCardDto activateCard(Long cardId) {
        BankCard card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        if (card.getStatus() != BankCard.CardStatus.BLOCKED) {
            throw new InvalidCardStatusException(cardId, card.getStatus(), "activate");
        }
        
        card.setStatus(BankCard.CardStatus.ACTIVE);
        BankCard savedCard = bankCardRepository.save(card);
        return new BankCardDto(savedCard);
    }
    
    public void deleteCard(Long cardId) {
        BankCard card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        // Only admins can delete cards
        if (!SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        
        bankCardRepository.delete(card);
    }
    
    public List<BankCard> getActiveCardsByUserId(Long userId) {
        return bankCardRepository.findActiveCardsByUserId(userId);
    }
    
    @Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
    public void checkExpiredCards() {
        List<BankCard> expiredCards = bankCardRepository.findExpiredActiveCards();
        for (BankCard card : expiredCards) {
            card.setStatus(BankCard.CardStatus.EXPIRED);
            bankCardRepository.save(card);
        }
    }
} 