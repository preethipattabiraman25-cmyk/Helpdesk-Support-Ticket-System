
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketMetrics;
import com.helpdesk.model.SLAPolicy;

import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.TicketMetricsRepository;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SLAMonitoringService {

    private final TicketRepository ticketRepository;
    private final TicketMetricsRepository metricsRepository;
    private final SLAService slaService;
    private final EscalationService escalationService;

    public SLAMonitoringService(
            TicketRepository ticketRepository,
            TicketMetricsRepository metricsRepository,
            SLAService slaService,
            EscalationService escalationService) {

        this.ticketRepository = ticketRepository;
        this.metricsRepository = metricsRepository;
        this.slaService = slaService;
        this.escalationService = escalationService;
    }

    // Check SLA deadlines every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void checkSLABreaches() {

        LocalDateTime now = LocalDateTime.now();

        List<Ticket> tickets = ticketRepository.findAll();
        List<SLAPolicy> policies = slaService.getActivePolicies();

        for (Ticket ticket : tickets) {

            if ("RESOLVED".equals(ticket.getStatus())
                    || "CLOSED".equals(ticket.getStatus())) {
                continue;
            }

            SLAPolicy policy = policies.stream()
                    .filter(p -> p.getPriority().equalsIgnoreCase(
                            ticket.getPriority()))
                    .findFirst()
                    .orElse(null);

            if (policy == null || ticket.getCreatedAt() == null) {
                continue;
            }

            TicketMetrics metrics = metricsRepository
                    .findByTicketId(ticket.getId())
                    .orElse(null);

            boolean responseBreached = false;
            boolean resolutionBreached = false;

            // Check response deadline
            if (metrics == null ||
                    metrics.getFirstResponseTime() == null) {

                LocalDateTime responseDeadline =
                        ticket.getCreatedAt()
                                .plusHours(policy.getResponseTime());

                responseBreached = now.isAfter(responseDeadline);
            }

            // Check resolution deadline
            if (metrics == null ||
                    metrics.getResolutionTime() == null) {

                LocalDateTime resolutionDeadline =
                        ticket.getCreatedAt()
                                .plusHours(policy.getResolutionTime());

                resolutionBreached = now.isAfter(resolutionDeadline);
            }

            // Trigger automatic escalation when a breach occurs
            if (responseBreached || resolutionBreached) {

                String reason;

                if (responseBreached && resolutionBreached) {
                    reason = "SLA response and resolution deadlines exceeded";
                } else if (responseBreached) {
                    reason = "SLA response deadline exceeded";
                } else {
                    reason = "SLA resolution deadline exceeded";
                }

                boolean escalated =
                        escalationService.automaticallyEscalateTicket(
                                ticket.getId(), reason);

                if (escalated) {
                    System.out.println(
                            "AUTOMATIC ESCALATION SUCCESS: Ticket ID "
                                    + ticket.getId());
                } else {
                    System.out.println(
                            "SLA BREACH DETECTED: Ticket ID "
                                    + ticket.getId()
                                    + " - No new escalation created");
                }
            }
        }
    }
}
