package com.example.walletservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {
    private Long senderWalletId;
    private BigDecimal senderNewBalance;
    private Long receiverWalletId;
    private BigDecimal receiverNewBalance;
    private LocalDateTime timestamp;
}