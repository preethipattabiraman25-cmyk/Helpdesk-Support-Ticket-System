
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketMetrics;
import com.helpdesk.repository.TicketMetricsRepository;
import com.helpdesk.repository.TicketRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TicketMetricsService {

    private final TicketMetricsRepository metricsRepository;
    private final TicketRepository ticketRepository;

    public TicketMetricsService(
            TicketMetricsRepository metricsRepository,
            TicketRepository ticketRepository) {

        this.metricsRepository = metricsRepository;
        this.ticketRepository = ticketRepository;
    }

    public void recordResolution(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ticket not found"));

        TicketMetrics metrics = metricsRepository
                .findByTicketId(ticketId)
                .orElseGet(TicketMetrics::new);

        if (metrics.getTicket() == null) {
            metrics.setTicket(ticket);
        }

        if (metrics.getResolutionTime() == null) {
            metrics.setResolutionTime(LocalDateTime.now());
            metricsRepository.save(metrics);
        }
    }
}
