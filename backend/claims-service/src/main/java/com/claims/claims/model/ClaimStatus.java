package com.claims.claims.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Claim lifecycle. The allowed transitions live here so the rules are in one place.
 *
 * SUBMITTED -> UNDER_REVIEW -> (INFO_REQUESTED <-> UNDER_REVIEW) -> APPROVED -> SETTLED
 *                           \-> REJECTED
 */
public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    INFO_REQUESTED,
    APPROVED,
    REJECTED,
    SETTLED;

    public boolean canMoveTo(ClaimStatus next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW;
            case UNDER_REVIEW -> next == INFO_REQUESTED || next == APPROVED || next == REJECTED;
            case INFO_REQUESTED -> next == UNDER_REVIEW;
            case APPROVED -> next == SETTLED;
            case REJECTED, SETTLED -> false;
        };
    }

    /** Statuses that still carry liability for the insurer (used for exposure). */
    public static Set<ClaimStatus> open() {
        return EnumSet.of(SUBMITTED, UNDER_REVIEW, INFO_REQUESTED, APPROVED);
    }
}
