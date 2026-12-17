
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketComment;
import com.helpdesk.model.TicketMetrics;
import com.helpdesk.model.User;

import com.helpdesk.repository.CommentRepository;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.TicketMetricsRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final TicketMetricsRepository ticketMetricsRepository;

    public CommentService(
            CommentRepository commentRepository,
            TicketRepository ticketRepository,
            TicketMetricsRepository ticketMetricsRepository) {

        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.ticketMetricsRepository = ticketMetricsRepository;
    }

    public TicketComment addComment(
            Long ticketId,
            String comment,
            User user) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ticket not found"));

        TicketComment ticketComment = new TicketComment();
        ticketComment.setTicket(ticket);
        ticketComment.setUser(user);
        ticketComment.setComment(comment);

        TicketComment savedComment = commentRepository.save(ticketComment);

        // Record the first response only when an agent comments.
        if ("AGENT".equals(user.getRole())) {

            TicketMetrics metrics = ticketMetricsRepository
                    .findByTicketId(ticketId)
                    .orElseGet(TicketMetrics::new);

            if (metrics.getTicket() == null) {
                metrics.setTicket(ticket);
            }

            if (metrics.getFirstResponseTime() == null) {
                metrics.setFirstResponseTime(LocalDateTime.now());
                ticketMetricsRepository.save(metrics);
            }
        }

        return savedComment;
    }

    public List<TicketComment> getComments(Long ticketId) {
        return commentRepository
                .findByTicketIdOrderByCreatedAtAsc(ticketId);
    }
}
