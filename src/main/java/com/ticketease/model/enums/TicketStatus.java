package com.ticketease.model.enums;

public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED;

    /**
     * Returns true if a transition from this status to the target status is allowed.
     * Allowed transitions: OPEN -> IN_PROGRESS, IN_PROGRESS -> RESOLVED.
     * Same-status updates are allowed for idempotency. RESOLVED is terminal.
     */
    public boolean canTransitionTo(TicketStatus target) {
        if (this == target) {
            return true;
        }
        return switch (this) {
            case OPEN -> target == IN_PROGRESS;
            case IN_PROGRESS -> target == RESOLVED;
            case RESOLVED -> false;
        };
    }

    /**
     * Returns true if a ticket with this status can be assigned to a user.
     * RESOLVED tickets cannot be assigned.
     */
    public boolean isAssignable() {
        return this == OPEN || this == IN_PROGRESS;
    }
}
