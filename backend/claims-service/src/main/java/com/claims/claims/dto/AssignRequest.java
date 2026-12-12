package com.claims.claims.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignRequest(@NotBlank String officer) {
}
