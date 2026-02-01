package com.ticketease.service;

import com.ticketease.dto.TicketCreateRequest;
import com.ticketease.dto.TicketUpdateRequest;
import com.ticketease.dto.TicketResponse;
import com.ticketease.exception.InvalidTicketStatusException;
import com.ticketease.exception.ResourceNotFoundException;
import com.ticketease.model.Ticket;
import com.ticketease.model.enums.TicketPriority;
import com.ticketease.model.enums.TicketStatus;
import com.ticketease.repository.TicketRepository;
import com.ticketease.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock // Don’t use real repositories — create fake ones
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks  // Create a real TicketService and inject the mocked repositories into it.
    private TicketService ticketService;

    private static final List<SimpleGrantedAuthority> ADMIN_AUTHORITIES =
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

    @BeforeEach
    void setSecurityContextForUpdateTests() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, ADMIN_AUTHORITIES));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Creating a ticket successfully")
    void createTicket_success() {
        TicketCreateRequest request = TicketCreateRequest.builder()
                .title("Test Ticket")
                .description("Test description")
                .priority(TicketPriority.MEDIUM)
                .build();

        Ticket savedTicket = Ticket.builder()
                .id(1L)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(TicketStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);

        TicketResponse response = ticketService.createTicket(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Ticket", response.getTitle());
        assertEquals("Test description", response.getDescription());
        assertEquals(TicketPriority.MEDIUM, response.getPriority());
        assertEquals(TicketStatus.OPEN, response.getStatus());

        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    @DisplayName("Updating ticket status with valid transition OPEN -> IN_PROGRESS")
    void updateTicket_validStatusTransition_openToInProgress() {
        Long ticketId = 1L;
        Ticket existingTicket = Ticket.builder()
                .id(ticketId)
                .title("Test")
                .description("Desc")
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.LOW)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        TicketUpdateRequest request = TicketUpdateRequest.builder()
                .status(TicketStatus.IN_PROGRESS)
                .build();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(existingTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = ticketService.updateTicket(ticketId, request);

        assertNotNull(response);
        assertEquals(TicketStatus.IN_PROGRESS, response.getStatus());
        assertEquals(TicketStatus.IN_PROGRESS, existingTicket.getStatus());

        verify(ticketRepository).findById(ticketId);
        verify(ticketRepository).save(existingTicket);
    }

    @Test
    @DisplayName("Throwing InvalidTicketStatusException for invalid transition OPEN -> RESOLVED")
    void updateTicket_invalidStatusTransition_throwsInvalidTicketStatusException() {
        Long ticketId = 1L;
        Ticket existingTicket = Ticket.builder()
                .id(ticketId)
                .title("Test")
                .description("Desc")
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.LOW)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        TicketUpdateRequest request = TicketUpdateRequest.builder()
                .status(TicketStatus.RESOLVED)
                .build();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(existingTicket));

        InvalidTicketStatusException ex = assertThrows(InvalidTicketStatusException.class,
                () -> ticketService.updateTicket(ticketId, request));

        assertTrue(ex.getMessage().contains("OPEN"));
        assertTrue(ex.getMessage().contains("RESOLVED"));

        verify(ticketRepository).findById(ticketId);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    @DisplayName("Throwing ResourceNotFoundException when ticket does not exist - getTicketById")
    void getTicketById_ticketNotFound_throwsResourceNotFoundException() {
        Long ticketId = 999L;
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> ticketService.getTicketById(ticketId));

        assertEquals("Ticket not found with id: " + ticketId, ex.getMessage());
        verify(ticketRepository).findById(ticketId);
    }

    @Test
    @DisplayName("Throwing ResourceNotFoundException when ticket does not exist - updateTicket")
    void updateTicket_ticketNotFound_throwsResourceNotFoundException() {
        Long ticketId = 999L;
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.empty());

        TicketUpdateRequest request = TicketUpdateRequest.builder().status(TicketStatus.IN_PROGRESS).build();

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> ticketService.updateTicket(ticketId, request));

        assertEquals("Ticket not found with id: " + ticketId, ex.getMessage());
        verify(ticketRepository).findById(ticketId);
        verify(ticketRepository, never()).save(any());
    }
}

/*
This file tests business logic in isolation using mocks.
It ensures TicketService behaves correctly under all conditions.
*/
