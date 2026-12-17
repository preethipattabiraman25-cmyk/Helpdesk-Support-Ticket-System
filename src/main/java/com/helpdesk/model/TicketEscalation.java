
package com.helpdesk.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_escalations")
public class TicketEscalation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "escalated_from")
    private User escalatedFrom;

    @ManyToOne
    @JoinColumn(name = "escalated_to")
    private User escalatedTo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    private LocalDateTime escalatedAt;

    @PrePersist
    protected void onCreate() {
        escalatedAt = LocalDateTime.now();
    }

    public TicketEscalation() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }

    public User getEscalatedFrom() { return escalatedFrom; }
    public void setEscalatedFrom(User escalatedFrom) {
        this.escalatedFrom = escalatedFrom;
    }

    public User getEscalatedTo() { return escalatedTo; }
    public void setEscalatedTo(User escalatedTo) {
        this.escalatedTo = escalatedTo;
    }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getEscalatedAt() { return escalatedAt; }
}
