package com.ticketease.model.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketStatusTest {

    @Test
    void openCanTransitionToInProgress() {
        assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.IN_PROGRESS));
    }

    @Test
    void openCannotTransitionToResolved() {
        assertFalse(TicketStatus.OPEN.canTransitionTo(TicketStatus.RESOLVED));
    }

    @Test
    void openCanTransitionToSameStatus() {
        assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.OPEN));
    }

    @Test
    void inProgressCanTransitionToResolved() {
        assertTrue(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.RESOLVED));
    }

    @Test
    void inProgressCannotTransitionToOpen() {
        assertFalse(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.OPEN));
    }

    @Test
    void inProgressCanTransitionToSameStatus() {
        assertTrue(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.IN_PROGRESS));
    }

    @Test
    void resolvedCannotTransitionToOpen() {
        assertFalse(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.OPEN));
    }

    @Test
    void resolvedCannotTransitionToInProgress() {
        assertFalse(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.IN_PROGRESS));
    }

    @Test
    void resolvedCanTransitionToSameStatus() {
        assertTrue(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.RESOLVED));
    }
}
