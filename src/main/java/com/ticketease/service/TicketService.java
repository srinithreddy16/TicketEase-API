package com.ticketease.service;

import com.ticketease.dto.TicketCreateRequest;
import com.ticketease.dto.TicketResponse;
import com.ticketease.dto.TicketUpdateRequest;
import com.ticketease.exception.InvalidTicketStatusException;
import com.ticketease.exception.ResourceNotFoundException;
import com.ticketease.exception.TicketNotAssignableException;
import com.ticketease.exception.UnauthorizedActionException;
import com.ticketease.exception.UserNotFoundException;
import com.ticketease.model.Ticket;
import com.ticketease.model.User;
import com.ticketease.model.enums.TicketStatus;
import com.ticketease.repository.TicketRepository;
import com.ticketease.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return mapToResponse(ticket);
    }

    public TicketResponse updateTicket(Long id, TicketUpdateRequest request) {
        ensureAdmin();
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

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
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }
        ticketRepository.deleteById(id);
    }

    public TicketResponse assignTicket(Long ticketId, Long userId) {
        ensureAdmin();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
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
     * Validates and applies a status transition. Throws InvalidTicketStatusException if the transition is not allowed.
     */
    private void updateTicketStatus(Ticket ticket, TicketStatus newStatus) {
        TicketStatus current = ticket.getStatus();
        if (!current.canTransitionTo(newStatus)) {
            throw new InvalidTicketStatusException("Invalid status transition from " + current + " to " + newStatus);
        }
        ticket.setStatus(newStatus);
    }

    private void ensureAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream()
                .noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            throw new UnauthorizedActionException("This action requires ADMIN role");
        }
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
