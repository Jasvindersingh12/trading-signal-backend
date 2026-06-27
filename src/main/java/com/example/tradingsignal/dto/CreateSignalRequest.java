package com.example.tradingsignal.dto;

import com.example.tradingsignal.enums.Direction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateSignalRequest {

    @NotBlank
    private String symbol;

    @NotNull
    private Direction direction;

    @NotNull
    @Positive
    private BigDecimal entryPrice;

    @NotNull
    @Positive
    private BigDecimal stopLoss;

    @NotNull
    @Positive
    private BigDecimal targetPrice;

    @NotNull
    private LocalDateTime entryTime;

    @NotNull
    private LocalDateTime expiryTime;
}