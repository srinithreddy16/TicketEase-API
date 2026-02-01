package com.ticketease.exception;

import com.ticketease.model.enums.TicketStatus;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Getter
public class TicketNotAssignableException extends RuntimeException {

    private final Long ticketId;
    private final TicketStatus status;

    public TicketNotAssignableException(Long ticketId, TicketStatus status) {
        super("Ticket cannot be assigned when status is " + status + " (ticket id: " + ticketId + ")");
        this.ticketId = ticketId;
        this.status = status;
    }
}
