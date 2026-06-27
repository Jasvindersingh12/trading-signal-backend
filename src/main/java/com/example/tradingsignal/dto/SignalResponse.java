package com.example.tradingsignal.dto;

import com.example.tradingsignal.enums.Direction;
import com.example.tradingsignal.enums.SignalStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SignalResponse {

    private Long id;
    private String symbol;
    private Direction direction;
    private BigDecimal entryPrice;
    private BigDecimal stopLoss;
    private BigDecimal targetPrice;
    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private LocalDateTime createdAt;
    private SignalStatus status;
    private BigDecimal realizedRoi;
}