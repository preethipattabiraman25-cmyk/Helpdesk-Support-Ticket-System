
package com.helpdesk.repository;

import com.helpdesk.model.TicketEscalation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EscalationRepository
        extends JpaRepository<TicketEscalation, Long> {

    List<TicketEscalation> findByTicketId(Long ticketId);

    boolean existsByTicketId(Long ticketId);
}
