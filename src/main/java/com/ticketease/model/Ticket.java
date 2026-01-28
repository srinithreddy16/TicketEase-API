package com.ticketease.model;

import com.ticketease.model.enums.TicketPriority;
import com.ticketease.model.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@EntityListeners(AuditingEntityListener.class) //
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // this field is required — it must have a value when inserting or updating.
    private String title;

    @Column(columnDefinition = "TEXT") // Using TEXT ensures the database can store long strings without truncation.
    private String description;

    @Enumerated(EnumType.STRING) //enums are stored as strings in DB.Example: OPEN, CLOSED → readable in DB.
    @Column(nullable = false)
    @Builder.Default // use default if not set in builder
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @ManyToOne(fetch = FetchType.LAZY) //Many tickets can be assigned to one user; user is loaded lazily only when accessed
    @JoinColumn(name = "assigned_to_user_id") // Foreign key column in tickets table that references User.id
    private User assignedTo;

    @CreatedDate // tracks creation timestamp, set once
    @Column(nullable = false, updatable = false) // this field is immutable after creation.
    private LocalDateTime createdAt;

    @LastModifiedDate // tracks last update timestamp, changes on every save
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}








/*
@CreatedDate and @LastModifiedDate are Spring Data JPA annotations that don’t work
by themselves. They need a mechanism to detect entity lifecycle events (insert/update).
That’s what AuditingEntityListener does:
It listens to entity lifecycle events (@PrePersist, @PreUpdate).
Automatically sets the fields marked with @CreatedDate and @LastModifiedDate.
 */



















































