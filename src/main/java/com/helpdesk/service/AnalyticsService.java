
package com.helpdesk.service;

import com.helpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    private final TicketRepository ticketRepository;

    public AnalyticsService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Map<String, Long> getTicketStatistics() {

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put("totalTickets",
                ticketRepository.count());

        statistics.put("newTickets",
                ticketRepository.countByStatus("NEW"));

        statistics.put("openTickets",
                ticketRepository.countByStatus("OPEN"));

        statistics.put("inProgressTickets",
                ticketRepository.countByStatus("IN_PROGRESS"));

        statistics.put("escalatedTickets",
                ticketRepository.countByStatus("ESCALATED"));

        statistics.put("resolvedTickets",
                ticketRepository.countByStatus("RESOLVED"));

        statistics.put("closedTickets",
                ticketRepository.countByStatus("CLOSED"));

        statistics.put("highPriority",
                ticketRepository.countByPriority("HIGH"));

        statistics.put("mediumPriority",
                ticketRepository.countByPriority("MEDIUM"));

        statistics.put("lowPriority",
                ticketRepository.countByPriority("LOW"));

        return statistics;
    }
}
