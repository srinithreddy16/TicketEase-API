package com.ticketease.exception;

import com.ticketease.model.enums.TicketStatus;
import lombok.Getter;

@Getter
public class InvalidStatusTransitionException extends RuntimeException {

    private final TicketStatus fromStatus;
    private final TicketStatus toStatus;

    public InvalidStatusTransitionException(TicketStatus from, TicketStatus to) {
        super("Invalid status transition from " + from + " to " + to);
        this.fromStatus = from;
        this.toStatus = to;
    }
}
