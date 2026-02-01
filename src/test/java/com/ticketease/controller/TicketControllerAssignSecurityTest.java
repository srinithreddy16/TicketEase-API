package com.ticketease.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketease.dto.TicketAssignRequest;
import com.ticketease.dto.TicketResponse;
import com.ticketease.model.enums.TicketPriority;
import com.ticketease.model.enums.TicketStatus;
import com.ticketease.service.TicketService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for ticket assignment with Spring Security.
 * Verifies that only ADMIN can assign tickets; USER receives 403.
 * This class tests security rules, not just controller logic.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketControllerAssignSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TicketService ticketService;

    @Test
    @DisplayName("USER role cannot assign tickets - returns 403 Forbidden")
    @WithMockUser(roles = "USER")
    void assignTicket_asUser_returns403() throws Exception {
        TicketAssignRequest request = TicketAssignRequest.builder().userId(2L).build();

        mockMvc.perform(put("/api/tickets/1/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(ticketService, never()).assignTicket(anyLong(), anyLong());
    }

    @Test
    @DisplayName("ADMIN role can assign tickets - returns 200 OK")
    @WithMockUser(roles = "ADMIN")
    void assignTicket_asAdmin_returns200() throws Exception {
        Long ticketId = 1L;
        Long userId = 2L;
        TicketAssignRequest request = TicketAssignRequest.builder().userId(userId).build();

        TicketResponse response = TicketResponse.builder()
                .id(ticketId)
                .title("Assigned Ticket")
                .description("Desc")
                .status(TicketStatus.IN_PROGRESS)
                .priority(TicketPriority.MEDIUM)
                .createdAt(LocalDateTime.now())
                .assignedToUserId(userId)
                .assignedToUsername("agent")
                .build();

        when(ticketService.assignTicket(ticketId, userId)).thenReturn(response);

        mockMvc.perform(put("/api/tickets/{id}/assign", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.assignedToUserId").value(2))
                .andExpect(jsonPath("$.assignedToUsername").value("agent"));

        verify(ticketService).assignTicket(ticketId, userId);
    }
}
