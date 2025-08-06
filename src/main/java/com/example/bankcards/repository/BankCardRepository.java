package com.example.bankcards.repository;

import com.example.bankcards.entity.BankCard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankCardRepository extends JpaRepository<BankCard, Long> {
    
    Optional<BankCard> findByCardNumber(String cardNumber);
    
    boolean existsByCardNumber(String cardNumber);
    
    Page<BankCard> findByUserId(Long userId, Pageable pageable);
    
    @Query("SELECT c FROM BankCard c WHERE c.user.id = :userId AND c.status = :status")
    Page<BankCard> findByUserIdAndStatus(@Param("userId") Long userId, 
                                        @Param("status") BankCard.CardStatus status, 
                                        Pageable pageable);
    
    @Query("SELECT c FROM BankCard c WHERE c.user.id = :userId AND c.status = 'ACTIVE' AND c.expiryDate >= CURRENT_DATE")
    List<BankCard> findActiveCardsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT c FROM BankCard c WHERE c.status = :status")
    Page<BankCard> findByStatus(@Param("status") BankCard.CardStatus status, Pageable pageable);
    
    @Query("SELECT c FROM BankCard c WHERE c.expiryDate < CURRENT_DATE AND c.status = 'ACTIVE'")
    List<BankCard> findExpiredActiveCards();
    
    @Query("SELECT c FROM BankCard c WHERE c.user.username LIKE %:username%")
    Page<BankCard> findByUsernameContaining(@Param("username") String username, Pageable pageable);
} 