package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Transaction management APIs")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    @PostMapping("/transfer")
    @Operation(summary = "Transfer between cards", description = "Transfer money between user's own cards")
    public ResponseEntity<Transaction> transfer(@Valid @RequestBody TransferRequest request) {
        Transaction transaction = transactionService.transferBetweenCards(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user transactions", description = "Get all transactions for a specific user")
    public ResponseEntity<Page<Transaction>> getUserTransactions(
            @Parameter(description = "User ID") @PathVariable Long userId,
            Pageable pageable) {
        Page<Transaction> transactions = transactionService.getUserTransactions(userId, pageable);
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/card/{cardId}")
    @Operation(summary = "Get card transactions", description = "Get all transactions for a specific card")
    public ResponseEntity<Page<Transaction>> getCardTransactions(
            @Parameter(description = "Card ID") @PathVariable Long cardId,
            Pageable pageable) {
        Page<Transaction> transactions = transactionService.getCardTransactions(cardId, pageable);
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/{transactionId}")
    @Operation(summary = "Get transaction by ID", description = "Get transaction details by ID")
    public ResponseEntity<Transaction> getTransaction(
            @Parameter(description = "Transaction ID") @PathVariable Long transactionId) {
        Transaction transaction = transactionService.getTransactionById(transactionId);
        return ResponseEntity.ok(transaction);
    }
} 