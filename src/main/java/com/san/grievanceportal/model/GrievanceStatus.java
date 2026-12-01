package com.san.grievanceportal.model;

import java.util.Set;

public enum GrievanceStatus {
    SUBMITTED,
    UNDER_REVIEW,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    REJECTED,
    ESCALATED;

    public Set<GrievanceStatus> allowedNext() {
        return switch (this) {
            case SUBMITTED    -> Set.of(UNDER_REVIEW, REJECTED, ESCALATED);
            case UNDER_REVIEW -> Set.of(IN_PROGRESS, REJECTED, ESCALATED);
            case IN_PROGRESS  -> Set.of(RESOLVED, ESCALATED);
            case ESCALATED    -> Set.of(IN_PROGRESS, REJECTED);
            case RESOLVED     -> Set.of(CLOSED);
            case REJECTED     -> Set.of(CLOSED);
            case CLOSED       -> Set.of();
        };
    }

    public boolean canTransitionTo(GrievanceStatus next) {
        return allowedNext().contains(next);
    }

}
