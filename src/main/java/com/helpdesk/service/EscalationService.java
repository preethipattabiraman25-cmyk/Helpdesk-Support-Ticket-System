
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.model.TicketEscalation;

import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.repository.EscalationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EscalationService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EscalationRepository escalationRepository;
    private final TicketActivityService ticketActivityService;

    public EscalationService(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            EscalationRepository escalationRepository,
            TicketActivityService ticketActivityService) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.escalationRepository = escalationRepository;
        this.ticketActivityService = ticketActivityService;
    }

    // Manual escalation
    @Transactional
    public Ticket escalateTicket(
            Long ticketId,
            Long escalatedById,
            Long escalatedToId,
            String reason) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ticket not found"));

        User escalatedBy = userRepository.findById(escalatedById)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        User escalatedTo = userRepository.findById(escalatedToId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Target agent not found"));

        boolean isAdmin = "ADMIN".equals(escalatedBy.getRole());

        boolean isAssignedAgent =
                ticket.getAssignedTo() != null &&
                ticket.getAssignedTo().getId().equals(escalatedById);

        if (!isAdmin && !isAssignedAgent) {
            throw new IllegalArgumentException(
                    "You are not authorized to escalate this ticket");
        }

        if (!"AGENT".equals(escalatedTo.getRole())) {
            throw new IllegalArgumentException(
                    "Escalation target must be an agent");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Escalation reason is required");
        }

        saveEscalation(
                ticket,
                ticket.getAssignedTo(),
                escalatedTo,
                reason
        );

        ticket.setAssignedTo(escalatedTo);
        ticket.setStatus("ESCALATED");

        Ticket updatedTicket = ticketRepository.save(ticket);

        ticketActivityService.recordActivity(
                ticketId,
                escalatedBy,
                "ESCALATED",
                "Ticket escalated to " + escalatedTo.getName()
                        + ". Reason: " + reason
        );

        return updatedTicket;
    }

    // Automatic escalation for SLA breaches
    @Transactional
    public boolean automaticallyEscalateTicket(
            Long ticketId,
            String reason) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElse(null);

        if (ticket == null ||
                "RESOLVED".equals(ticket.getStatus()) ||
                "CLOSED".equals(ticket.getStatus())) {
            return false;
        }

        if (escalationRepository.existsByTicketId(ticketId)) {
            return false;
        }

        List<User> agents = userRepository.findByRole("AGENT");

        User currentAgent = ticket.getAssignedTo();

        User nextAgent = agents.stream()
                .filter(agent -> currentAgent == null ||
                        !agent.getId().equals(currentAgent.getId()))
                .findFirst()
                .orElse(null);

        if (nextAgent == null) {
            return false;
        }

        saveEscalation(
                ticket,
                currentAgent,
                nextAgent,
                reason
        );

        ticket.setAssignedTo(nextAgent);
        ticket.setStatus("ESCALATED");

        ticketRepository.save(ticket);

        ticketActivityService.recordActivity(
                ticketId,
                null,
                "AUTO_ESCALATED",
                "Automatically escalated to "
                        + nextAgent.getName()
                        + ". Reason: " + reason
        );

        return true;
    }

    // Save escalation history
    private void saveEscalation(
            Ticket ticket,
            User from,
            User to,
            String reason) {

        TicketEscalation escalation = new TicketEscalation();

        escalation.setTicket(ticket);
        escalation.setEscalatedFrom(from);
        escalation.setEscalatedTo(to);
        escalation.setReason(reason);

        escalationRepository.save(escalation);
    }

    // Get escalation history
    public List<TicketEscalation> getEscalationHistory(
            Long ticketId) {

        return escalationRepository.findByTicketId(ticketId);
    }
}
