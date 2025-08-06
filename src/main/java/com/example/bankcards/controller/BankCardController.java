package com.example.bankcards.controller;

import com.example.bankcards.dto.BankCardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.service.BankCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
@Tag(name = "Bank Cards", description = "Bank card management APIs")
public class BankCardController {
    
    private final BankCardService bankCardService;
    
    public BankCardController(BankCardService bankCardService) {
        this.bankCardService = bankCardService;
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new card", description = "Create a new bank card (Admin only)")
    public ResponseEntity<BankCardDto> createCard(@Valid @RequestBody CreateCardRequest request) {
        BankCardDto card = bankCardService.createCard(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }
    
    @GetMapping("/{cardId}")
    @Operation(summary = "Get card by ID", description = "Get card details by ID")
    public ResponseEntity<BankCardDto> getCard(@Parameter(description = "Card ID") @PathVariable Long cardId) {
        BankCardDto card = bankCardService.getCardById(cardId);
        return ResponseEntity.ok(card);
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user cards", description = "Get all cards for a specific user")
    public ResponseEntity<Page<BankCardDto>> getUserCards(
            @Parameter(description = "User ID") @PathVariable Long userId,
            Pageable pageable) {
        Page<BankCardDto> cards = bankCardService.getUserCards(userId, pageable);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all cards", description = "Get all cards in the system (Admin only)")
    public ResponseEntity<Page<BankCardDto>> getAllCards(Pageable pageable) {
        Page<BankCardDto> cards = bankCardService.getAllCards(pageable);
        return ResponseEntity.ok(cards);
    }
    
    @PutMapping("/{cardId}/block")
    @Operation(summary = "Block card", description = "Block a card")
    public ResponseEntity<BankCardDto> blockCard(@Parameter(description = "Card ID") @PathVariable Long cardId) {
        BankCardDto card = bankCardService.blockCard(cardId);
        return ResponseEntity.ok(card);
    }
    
    @PutMapping("/{cardId}/activate")
    @Operation(summary = "Activate card", description = "Activate a blocked card")
    public ResponseEntity<BankCardDto> activateCard(@Parameter(description = "Card ID") @PathVariable Long cardId) {
        BankCardDto card = bankCardService.activateCard(cardId);
        return ResponseEntity.ok(card);
    }
    
    @DeleteMapping("/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete card", description = "Delete a card (Admin only)")
    public ResponseEntity<Void> deleteCard(@Parameter(description = "Card ID") @PathVariable Long cardId) {
        bankCardService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }
} 