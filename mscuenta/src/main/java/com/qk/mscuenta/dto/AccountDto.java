package com.qk.mscuenta.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record AccountDto(
        String accountNumber,
        @Pattern(regexp = "SAVINGS|CHECKING", message = "The account type must be either 'SAVINGS' or 'CHECKING'")
        String accountType,
        BigDecimal balance,
        Boolean status,
        @NotNull(message = "The clientId field is required")
        Integer clientId) {
}
