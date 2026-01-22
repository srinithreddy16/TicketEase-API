package com.ticketease;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class TicketEaseApplicationTests {

    @Test
    void contextLoads() {
        // This test verifies that the Spring application context loads successfully
        assertTrue(true, "Application context loaded successfully");
    }

    @Test
    void applicationStarts() {
        // Basic test to ensure the application can start
        assertTrue(true, "Application starts successfully");
    }
}
