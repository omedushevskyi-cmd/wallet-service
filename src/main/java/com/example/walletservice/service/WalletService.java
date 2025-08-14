package com.example.walletservice.service;

import com.example.walletservice.entity.Transaction;
import com.example.walletservice.entity.TransactionType;
import com.example.walletservice.entity.Wallet;
import com.example.walletservice.exception.InsufficientFundsException;
import com.example.walletservice.exception.WalletNotFoundException;
import com.example.walletservice.repository.TransactionRepository;
import com.example.walletservice.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public BigDecimal getBalance(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet with ID " + walletId + " not found."));
        return wallet.getBalance();
    }

    public List<Transaction> getTransactions(Long walletId) {
        return transactionRepository.findAllWithWalletById(walletId);
    }

    @Transactional
    public Wallet makeTransaction(Long walletId, BigDecimal amount, TransactionType type) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be a positive value.");
        }
        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet with ID " + walletId + " not found."));

        if (type == TransactionType.WITHDRAWAL) {
            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds. Current balance is " + wallet.getBalance());
            }
            wallet.setBalance(wallet.getBalance().subtract(amount));
        } else if (type == TransactionType.DEPOSIT) {
            wallet.setBalance(wallet.getBalance().add(amount));
        }

        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setTimestamp(LocalDateTime.now());

        transactionRepository.save(transaction);

        return wallet;
    }

    @Transactional
    public List<Wallet> transfer(Long senderWalletId, Long receiverWalletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be a positive value.");
        }

        if (senderWalletId.equals(receiverWalletId)) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet.");
        }

        Wallet senderWallet = walletRepository.findByIdWithLock(senderWalletId)
                .orElseThrow(() -> new WalletNotFoundException("Sender wallet with ID " + senderWalletId + " not found."));

        Wallet receiverWallet = walletRepository.findByIdWithLock(receiverWalletId)
                .orElseThrow(() -> new WalletNotFoundException("Receiver wallet with ID " + receiverWalletId + " not found."));

        if (senderWallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in sender wallet. Current balance is " + senderWallet.getBalance());
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
        receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);

        Transaction senderTransaction = new Transaction();
        senderTransaction.setWallet(senderWallet);
        senderTransaction.setAmount(amount);
        senderTransaction.setType(TransactionType.WITHDRAWAL);
        senderTransaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(senderTransaction);

        Transaction receiverTransaction = new Transaction();
        receiverTransaction.setWallet(receiverWallet);
        receiverTransaction.setAmount(amount);
        receiverTransaction.setType(TransactionType.DEPOSIT);
        receiverTransaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(receiverTransaction);

        return List.of(senderWallet, receiverWallet);
    }

    public BigDecimal getBalanceAtDate(Long walletId, LocalDateTime date) {
        walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet with ID " + walletId + " not found."));

        return transactionRepository.calculateBalanceAtDate(walletId, date);
    }

}