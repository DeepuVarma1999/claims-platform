package com.claims.claims.dto;

import com.claims.claims.model.Claim;
import com.claims.claims.model.ClaimStatus;
import com.claims.claims.model.ClaimType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ClaimResponse(
        Long id,
        String claimNumber,
        String claimantName,
        String claimantEmail,
        String market,
        ClaimType claimType,
        String description,
        LocalDate incidentDate,
        BigDecimal claimedAmount,
        BigDecimal reserveAmount,
        ClaimStatus status,
        String assignedOfficer,
        Instant createdAt,
        Instant updatedAt) {

    public static ClaimResponse from(Claim c) {
        return new ClaimResponse(c.getId(), c.getClaimNumber(), c.getClaimantName(),
                c.getClaimantEmail(), c.getMarket(), c.getClaimType(), c.getDescription(),
                c.getIncidentDate(), c.getClaimedAmount(), c.getReserveAmount(), c.getStatus(),
                c.getAssignedOfficer(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
