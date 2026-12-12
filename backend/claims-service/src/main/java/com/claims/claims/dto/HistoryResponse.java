package com.claims.claims.dto;

import com.claims.claims.model.ClaimHistory;
import com.claims.claims.model.ClaimStatus;
import java.time.Instant;

public record HistoryResponse(ClaimStatus from, ClaimStatus to, String actor, String note, Instant at) {

    public static HistoryResponse from(ClaimHistory h) {
        return new HistoryResponse(h.getFromStatus(), h.getToStatus(), h.getActor(),
                h.getNote(), h.getCreatedAt());
    }
}
