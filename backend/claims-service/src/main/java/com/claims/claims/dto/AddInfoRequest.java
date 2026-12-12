package com.claims.claims.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Claimant answers an information request. Email is used as a simple ownership check. */
public record AddInfoRequest(
        @NotBlank @Email String claimantEmail,
        @NotBlank String message) {
}
