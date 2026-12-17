
package com.helpdesk.repository;

import com.helpdesk.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Existing methods
    List<Ticket> findByStatus(String status);

    List<Ticket> findByPriority(String priority);

    List<Ticket> findByCategory(String category);

    List<Ticket> findByCreatedById(Long userId);

    List<Ticket> findByAssignedToId(Long agentId);

    List<Ticket> findByCreatedByIdAndStatus(
            Long userId, String status);

    List<Ticket> findByCreatedByIdAndPriority(
            Long userId, String priority);

    List<Ticket> findByCreatedByIdAndCategory(
            Long userId, String category);

    // Analytics count methods
    long countByStatus(String status);

    long countByPriority(String priority);
}
