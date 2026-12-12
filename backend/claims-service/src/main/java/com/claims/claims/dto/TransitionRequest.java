package com.claims.claims.dto;

import com.claims.claims.model.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

/** Officer moves a claim forward. reserveAmount is optional (officer may revise the reserve). */
public record TransitionRequest(
        @NotNull ClaimStatus to,
        @NotBlank String officer,
        String note,
        @PositiveOrZero BigDecimal reserveAmount) {
}
