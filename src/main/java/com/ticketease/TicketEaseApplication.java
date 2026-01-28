package com.ticketease;

import com.ticketease.model.Ticket;
import com.ticketease.model.User;
import com.ticketease.model.enums.Role;
import com.ticketease.model.enums.TicketPriority;
import com.ticketease.repository.TicketRepository;
import com.ticketease.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableJpaAuditing
public class TicketEaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketEaseApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, TicketRepository ticketRepository,
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if admin user already exists
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        // Create admin user if it doesn't exist
                        User newAdmin = User.builder()
                                .username("admin")
                                .password(passwordEncoder.encode("admin123"))
                                .role(Role.ADMIN)
                                .build();
                        return userRepository.save(newAdmin);
                    });

            // Check if test ticket already exists
            boolean ticketExists = ticketRepository.findAll().stream()
                    .anyMatch(ticket -> "Test Ticket".equals(ticket.getTitle()) 
                            && admin.equals(ticket.getAssignedTo()));

            if (!ticketExists) {
                // Create test ticket
                Ticket testTicket = Ticket.builder()
                        .title("Test Ticket")
                        .description("This is a test ticket created on application startup")
                        .priority(TicketPriority.MEDIUM)
                        .assignedTo(admin)
                        .build();
                ticketRepository.save(testTicket);
            }
        };
    }
}
