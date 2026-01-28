package com.ticketease.repository;

import com.ticketease.model.Ticket;
import com.ticketease.model.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> { // data type of primary key which is @ID

    List<Ticket> findByStatus(TicketStatus status);
}
