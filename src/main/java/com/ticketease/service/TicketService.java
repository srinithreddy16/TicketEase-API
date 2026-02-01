package com.ticketease.service;

import com.ticketease.dto.TicketCreateRequest;
import com.ticketease.dto.TicketResponse;
import com.ticketease.dto.TicketUpdateRequest;
import com.ticketease.exception.InvalidStatusTransitionException;
import com.ticketease.exception.TicketNotAssignableException;
import com.ticketease.exception.TicketNotFoundException;
import com.ticketease.exception.UserNotFoundException;
import com.ticketease.model.Ticket;
import com.ticketease.model.User;
import com.ticketease.model.enums.TicketStatus;
import com.ticketease.repository.TicketRepository;
import com.ticketease.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketService {

    @Autowired
    private final TicketRepository ticketRepository; // Constructor Injection
    @Autowired
    private final UserRepository userRepository;   // Constructor Injection

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public TicketResponse createTicket(TicketCreateRequest request) {
        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);
        return mapToResponse(savedTicket);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        return mapToResponse(ticket);
    }

    public TicketResponse updateTicket(Long id, TicketUpdateRequest request) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (request.getTitle() != null) {
            ticket.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            ticket.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            updateTicketStatus(ticket, request.getStatus());
        }
        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }

        Ticket updatedTicket = ticketRepository.save(ticket);
        return mapToResponse(updatedTicket);
    }

    public void deleteTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new TicketNotFoundException(id);
        }
        ticketRepository.deleteById(id);
    }

    public TicketResponse assignTicket(Long ticketId, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        if (!ticket.getStatus().isAssignable()) {
            throw new TicketNotAssignableException(ticketId, ticket.getStatus());
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        ticket.setAssignedTo(user);
        Ticket updated = ticketRepository.save(ticket);
        return mapToResponse(updated);
    }

    /**
     * Validates and applies a status transition. Throws InvalidStatusTransitionException if the transition is not allowed.
     */
    private void updateTicketStatus(Ticket ticket, TicketStatus newStatus) {
        TicketStatus current = ticket.getStatus();
        if (!current.canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(current, newStatus);
        }
        ticket.setStatus(newStatus);
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        User assignedTo = ticket.getAssignedTo();
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .createdAt(ticket.getCreatedAt())
                .assignedToUserId(assignedTo != null ? assignedTo.getId() : null)
                .assignedToUsername(assignedTo != null ? assignedTo.getUsername() : null)
                .build();
    }
}
