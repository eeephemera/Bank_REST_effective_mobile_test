package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientBalanceException;
import com.example.bankcards.exception.InvalidCardStatusException;
import com.example.bankcards.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final BankCardService bankCardService;
    private final UserService userService;
    
    public TransactionService(TransactionRepository transactionRepository, 
                            BankCardService bankCardService, 
                            UserService userService) {
        this.transactionRepository = transactionRepository;
        this.bankCardService = bankCardService;
        this.userService = userService;
    }
    
    public Transaction transferBetweenCards(TransferRequest request) {
        // Get current user
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Get cards
        List<BankCard> userCards = bankCardService.getActiveCardsByUserId(currentUser.getId());
        
        BankCard fromCard = userCards.stream()
                .filter(card -> card.getId().equals(request.getFromCardId()))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(request.getFromCardId()));
        
        BankCard toCard = userCards.stream()
                .filter(card -> card.getId().equals(request.getToCardId()))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(request.getToCardId()));
        
        // Validate cards
        if (!fromCard.canBeUsed()) {
            throw new InvalidCardStatusException(fromCard.getId(), fromCard.getStatus(), "transfer from");
        }
        
        if (!toCard.canBeUsed()) {
            throw new InvalidCardStatusException(toCard.getId(), toCard.getStatus(), "transfer to");
        }
        
        // Check if cards belong to the same user
        if (!fromCard.getUser().getId().equals(toCard.getUser().getId())) {
            throw new RuntimeException("Can only transfer between your own cards");
        }
        
        // Check balance
        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(fromCard.getId(), fromCard.getBalance(), request.getAmount());
        }
        
        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setFromCard(fromCard);
        transaction.setToCard(toCard);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setStatus(Transaction.TransactionStatus.PENDING);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        try {
            // Perform transfer
            if (fromCard.subtractBalance(request.getAmount())) {
                toCard.addBalance(request.getAmount());
                
                // Update transaction status
                savedTransaction.setStatus(Transaction.TransactionStatus.COMPLETED);
                transactionRepository.save(savedTransaction);
            } else {
                savedTransaction.setStatus(Transaction.TransactionStatus.FAILED);
                transactionRepository.save(savedTransaction);
                throw new InsufficientBalanceException(fromCard.getId(), fromCard.getBalance(), request.getAmount());
            }
        } catch (Exception e) {
            savedTransaction.setStatus(Transaction.TransactionStatus.FAILED);
            transactionRepository.save(savedTransaction);
            throw e;
        }
        
        return savedTransaction;
    }
    
    public Page<Transaction> getUserTransactions(Long userId, Pageable pageable) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Users can only see their own transactions, admins can see all
        if (!currentUser.getId().equals(userId) && 
            !SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new RuntimeException("Access denied");
        }
        
        return transactionRepository.findByUserId(userId, pageable);
    }
    
    public Page<Transaction> getCardTransactions(Long cardId, Pageable pageable) {
        // Check if user has access to this card
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        List<BankCard> userCards = bankCardService.getActiveCardsByUserId(currentUser.getId());
        boolean hasAccess = userCards.stream().anyMatch(card -> card.getId().equals(cardId)) ||
                SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!hasAccess) {
            throw new RuntimeException("Access denied");
        }
        
        return transactionRepository.findByCardId(cardId, pageable);
    }
    
    public Transaction getTransactionById(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));
    }
} 