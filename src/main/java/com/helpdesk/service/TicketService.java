
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketMetricsService ticketMetricsService;
    private final TicketActivityService ticketActivityService;

    public TicketService(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            TicketMetricsService ticketMetricsService,
            TicketActivityService ticketActivityService) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.ticketMetricsService = ticketMetricsService;
        this.ticketActivityService = ticketActivityService;
    }

    // Create a new ticket
    public Ticket createTicket(
            String title,
            String description,
            String category,
            String priority,
            User customer) {

        Ticket ticket = new Ticket();

        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setStatus("NEW");
        ticket.setCreatedBy(customer);

        Ticket savedTicket = ticketRepository.save(ticket);

        ticketActivityService.recordActivity(
                savedTicket.getId(),
                customer,
                "CREATED",
                "Ticket created: " + savedTicket.getTitle()
        );

        return savedTicket;
    }

    // Get all tickets
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    // Get ticket by ID
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ticket not found"));
    }

    // Get customer tickets
    public List<Ticket> getCustomerTickets(User customer) {
        return ticketRepository.findByCreatedById(customer.getId());
    }

    // Get tickets assigned to an agent
    public List<Ticket> getAgentTickets(Long agentId) {
        return ticketRepository.findByAssignedToId(agentId);
    }

    // Update ticket status by assigned agent
    public Ticket updateAgentTicketStatus(
            Long ticketId,
            Long agentId,
            String newStatus) {

        Ticket ticket = getTicketById(ticketId);

        if (ticket.getAssignedTo() == null ||
                !ticket.getAssignedTo().getId().equals(agentId)) {

            throw new IllegalArgumentException(
                    "You are not authorized to update this ticket");
        }

        List<String> allowedStatuses = List.of(
                "OPEN",
                "IN_PROGRESS",
                "ESCALATED",
                "RESOLVED",
                "CLOSED"
        );

        if (newStatus == null ||
                !allowedStatuses.contains(newStatus)) {

            throw new IllegalArgumentException("Invalid ticket status");
        }

        String oldStatus = ticket.getStatus();

        ticket.setStatus(newStatus);

        Ticket updatedTicket = ticketRepository.save(ticket);

        if (!newStatus.equals(oldStatus)) {

            ticketActivityService.recordActivity(
                    ticketId,
                    ticket.getAssignedTo(),
                    "STATUS_CHANGED",
                    "Ticket status changed from "
                            + oldStatus + " to " + newStatus
            );
        }

        // Record resolution time
       if ("RESOLVED".equals(newStatus)
        && !"RESOLVED".equals(oldStatus)) {

    ticketMetricsService.recordResolution(ticketId);

    ticketActivityService.recordActivity(
            ticketId,
            ticket.getAssignedTo(),
            "RESOLVED",
            "Ticket resolved successfully"
    );
}

        return updatedTicket;
    }

    // Filter customer tickets
    public List<Ticket> filterCustomerTickets(
            User customer,
            String status,
            String priority,
            String category) {

        return getCustomerTickets(customer).stream()
                .filter(ticket ->
                        status == null || status.isEmpty()
                                || ticket.getStatus().equals(status))
                .filter(ticket ->
                        priority == null || priority.isEmpty()
                                || ticket.getPriority().equals(priority))
                .filter(ticket ->
                        category == null || category.isEmpty()
                                || ticket.getCategory().equals(category))
                .toList();
    }

    // Assign ticket to an agent
    public Ticket assignTicket(Long ticketId, Long agentId) {

        Ticket ticket = getTicketById(ticketId);

        User agent = userRepository.findById(agentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Agent not found"));

        if (!"AGENT".equals(agent.getRole())) {
            throw new IllegalArgumentException(
                    "Selected user is not an agent");
        }

        ticket.setAssignedTo(agent);

        Ticket updatedTicket = ticketRepository.save(ticket);

        ticketActivityService.recordActivity(
                ticketId,
                agent,
                "ASSIGNED",
                "Ticket assigned to agent: " + agent.getName()
        );

        return updatedTicket;
    }
}
