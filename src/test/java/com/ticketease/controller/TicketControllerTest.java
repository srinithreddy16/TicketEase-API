package com.ticketease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketease.dto.TicketCreateRequest;
import com.ticketease.dto.TicketResponse;
import com.ticketease.exception.GlobalExceptionHandler;
import com.ticketease.exception.ResourceNotFoundException;
import com.ticketease.model.enums.TicketPriority;
import com.ticketease.model.enums.TicketStatus;
import com.ticketease.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests using MockMvc with standalone setup (no full Spring context).
 * TicketService is mocked; GlobalExceptionHandler is applied for error responses.
 */
@ExtendWith(MockitoExtension.class)
class TicketControllerTest {

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private TicketController ticketController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ticketController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    @DisplayName("POST /api/tickets returns 201 CREATED")
    void createTicket_returns201Created() throws Exception {
        TicketCreateRequest request = TicketCreateRequest.builder()
                .title("Test Ticket")
                .description("Test description")
                .priority(TicketPriority.MEDIUM)
                .build();

        TicketResponse response = TicketResponse.builder()
                .id(1L)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TicketStatus.OPEN)
                .priority(request.getPriority())
                .createdAt(LocalDateTime.now())
                .build();

        when(ticketService.createTicket(any(TicketCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Ticket"))
                .andExpect(jsonPath("$.description").value("Test description"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(ticketService).createTicket(any(TicketCreateRequest.class));
    }

    @Test
    @DisplayName("GET /api/tickets/{id} returns 200 OK")
    void getTicketById_returns200Ok() throws Exception {
        Long ticketId = 1L;
        TicketResponse response = TicketResponse.builder()
                .id(ticketId)
                .title("Test Ticket")
                .description("Test description")
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.LOW)
                .createdAt(LocalDateTime.now())
                .build();

        when(ticketService.getTicketById(ticketId)).thenReturn(response);

        mockMvc.perform(get("/api/tickets/{id}", ticketId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Ticket"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("LOW"));

        verify(ticketService).getTicketById(ticketId);
    }

    @Test
    @DisplayName("GET /api/tickets/{id} for invalid ID returns 404")
    void getTicketById_invalidId_returns404() throws Exception {
        Long invalidId = 999L;
        when(ticketService.getTicketById(invalidId))
                .thenThrow(new ResourceNotFoundException("Ticket not found with id: " + invalidId));

        mockMvc.perform(get("/api/tickets/{id}", invalidId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Ticket not found with id: " + invalidId))
                .andExpect(jsonPath("$.path").value("/api/tickets/999"));

        verify(ticketService).getTicketById(invalidId);
    }

    @Test
    @DisplayName("Validation error returns 400 with error message")
    void createTicket_validationError_returns400() throws Exception {
        String invalidBody = "{\"title\":\"\",\"description\":\"\",\"priority\":null}";

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.errors").exists())
                .andExpect(jsonPath("$.path").value("/api/tickets"));

        verify(ticketService, never()).createTicket(any());
    }
}
