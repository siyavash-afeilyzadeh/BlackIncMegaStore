package com.black.blackincmegastore.financials.dto.transaction;

import com.black.blackincmegastore.financials.entity.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;


public record TransactionRequest(
        @NotNull TransactionType type,
        @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(max = 500) String description,
        @Positive Long cashierId,
        @Positive Long bankAccountId) {
}
