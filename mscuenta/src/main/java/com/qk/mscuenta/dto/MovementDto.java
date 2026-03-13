package com.qk.mscuenta.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementDto(
        Integer id,
        LocalDateTime date,
        String movementType,
        @NotNull(message = "The amount field is required")
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        @NotNull(message = "The accountNumber field is required")
        @NotEmpty(message = "The accountNumber field must not be empty")
        String accountNumber
) {
}
