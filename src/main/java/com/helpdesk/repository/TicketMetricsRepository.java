
package com.helpdesk.repository;

import com.helpdesk.model.TicketMetrics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketMetricsRepository
        extends JpaRepository<TicketMetrics, Long> {

    Optional<TicketMetrics> findByTicketId(Long ticketId);
}
