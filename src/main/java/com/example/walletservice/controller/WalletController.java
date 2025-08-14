package com.example.walletservice.controller;

import com.example.walletservice.dto.TransactionRequest;
import com.example.walletservice.dto.TransactionResponse;
import com.example.walletservice.dto.TransferRequest;
import com.example.walletservice.dto.TransferResponse;
import com.example.walletservice.entity.Transaction;
import com.example.walletservice.entity.Wallet;
import com.example.walletservice.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/{walletId}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long walletId) {
        BigDecimal balance = walletService.getBalance(walletId);
        return ResponseEntity.ok(balance);
    }

    @GetMapping("/{walletId}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable Long walletId) {
        List<Transaction> transactions = walletService.getTransactions(walletId);
        return ResponseEntity.ok(transactions);
    }


    @PostMapping("/transaction")
    public ResponseEntity<TransactionResponse> processTransaction(@Valid @RequestBody TransactionRequest request) {
        Wallet updatedWallet = walletService.makeTransaction(request.getWalletId(), request.getAmount(), request.getType());
        TransactionResponse response = new TransactionResponse(
                updatedWallet.getId(),
                updatedWallet.getBalance(),
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        List<Wallet> updatedWallets = walletService.transfer(request.getSenderWalletId(), request.getReceiverWalletId(), request.getAmount());
        TransferResponse response = new TransferResponse(
                updatedWallets.get(0).getId(),
                updatedWallets.get(0).getBalance(),
                updatedWallets.get(1).getId(),
                updatedWallets.get(1).getBalance(),
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{walletId}/balance/at-date")
    public ResponseEntity<BigDecimal> getBalanceAtDate(
            @PathVariable Long walletId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        BigDecimal balance = walletService.getBalanceAtDate(walletId, date);
        return ResponseEntity.ok(balance);
    }
}