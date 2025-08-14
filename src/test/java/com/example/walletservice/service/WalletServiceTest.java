package com.example.walletservice.service;

import com.example.walletservice.entity.TransactionType;
import com.example.walletservice.entity.Wallet;
import com.example.walletservice.exception.InsufficientFundsException;
import com.example.walletservice.exception.WalletNotFoundException;
import com.example.walletservice.repository.TransactionRepository;
import com.example.walletservice.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletService walletService;

    private Wallet wallet;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        wallet = new Wallet();
        wallet.setId(1L);
        wallet.setBalance(BigDecimal.valueOf(100));
    }

    @Test
    void depositShouldAddMoney() {
        when(walletRepository.findByIdWithLock(1L)).thenReturn(Optional.of(wallet));

        walletService.makeTransaction(1L, BigDecimal.valueOf(50), TransactionType.DEPOSIT);

        assertEquals(BigDecimal.valueOf(150), wallet.getBalance());
        verify(walletRepository).save(wallet);
    }

    @Test
    void withdrawShouldTakeMoney() {
        when(walletRepository.findByIdWithLock(1L)).thenReturn(Optional.of(wallet));

        walletService.makeTransaction(1L, BigDecimal.valueOf(30), TransactionType.WITHDRAWAL);

        assertEquals(BigDecimal.valueOf(70), wallet.getBalance());
        verify(walletRepository).save(wallet);
    }

    @Test
    void withdrawShouldFailIfNotEnoughMoney() {
        when(walletRepository.findByIdWithLock(1L)).thenReturn(Optional.of(wallet));

        assertThrows(InsufficientFundsException.class, () ->
                walletService.makeTransaction(1L, BigDecimal.valueOf(200), TransactionType.WITHDRAWAL));
    }

    @Test
    void transferShouldMoveMoney() {
        Wallet receiver = new Wallet();
        receiver.setId(2L);
        receiver.setBalance(BigDecimal.valueOf(50));

        when(walletRepository.findByIdWithLock(1L)).thenReturn(Optional.of(wallet));
        when(walletRepository.findByIdWithLock(2L)).thenReturn(Optional.of(receiver));

        walletService.transfer(1L, 2L, BigDecimal.valueOf(40));

        assertEquals(BigDecimal.valueOf(60), wallet.getBalance());
        assertEquals(BigDecimal.valueOf(90), receiver.getBalance());
    }

    @Test
    void getBalanceAtDateShouldReturnValue() {
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(transactionRepository.calculateBalanceAtDate(eq(1L), any(LocalDateTime.class)))
                .thenReturn(BigDecimal.valueOf(80));

        BigDecimal result = walletService.getBalanceAtDate(1L, LocalDateTime.now());

        assertEquals(BigDecimal.valueOf(80), result);
    }

    @Test
    void getBalanceAtDateShouldFailIfWalletMissing() {
        when(walletRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class, () ->
                walletService.getBalanceAtDate(99L, LocalDateTime.now()));
    }

    @Test
    void transferShouldFailIfSameWalletId() {
        assertThrows(IllegalArgumentException.class, () ->
                walletService.transfer(1L, 1L, BigDecimal.valueOf(50))
        );
        verify(walletRepository, never()).findByIdWithLock(anyLong());
        verify(transactionRepository, never()).save(any());
    }
}
