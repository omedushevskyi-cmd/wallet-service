package com.example.walletservice.repository;

import com.example.walletservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.wallet WHERE t.wallet.id = :walletId")
    List<Transaction> findAllWithWalletById(@Param("walletId") Long walletId);

    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE -t.amount END), 0) " +
            "FROM Transaction t WHERE t.wallet.id = :walletId AND t.timestamp < :date")
    BigDecimal calculateBalanceAtDate(@Param("walletId") Long walletId, @Param("date") LocalDateTime date);
}
