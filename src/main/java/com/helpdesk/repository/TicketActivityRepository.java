
package com.helpdesk.repository;

import com.helpdesk.model.TicketActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketActivityRepository
        extends JpaRepository<TicketActivity, Long> {

    List<TicketActivity> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    List<TicketActivity> findAllByOrderByCreatedAtDesc();
}
