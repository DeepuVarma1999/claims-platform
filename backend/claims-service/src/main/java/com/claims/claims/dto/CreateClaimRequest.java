package com.claims.claims.dto;

import com.claims.claims.model.ClaimType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateClaimRequest(
        @NotBlank String claimantName,
        @NotBlank @Email String claimantEmail,
        @NotBlank @Size(max = 10) String market,
        @NotNull ClaimType claimType,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotNull @Positive BigDecimal claimedAmount) {
}
