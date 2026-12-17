
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketActivity;
import com.helpdesk.model.User;

import com.helpdesk.repository.TicketActivityRepository;
import com.helpdesk.repository.TicketRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketActivityService {

    private final TicketActivityRepository activityRepository;
    private final TicketRepository ticketRepository;

    public TicketActivityService(
            TicketActivityRepository activityRepository,
            TicketRepository ticketRepository) {

        this.activityRepository = activityRepository;
        this.ticketRepository = ticketRepository;
    }

    // Record a ticket activity
    public void recordActivity(
            Long ticketId,
            User performedBy,
            String activityType,
            String description) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ticket not found"));

        TicketActivity activity = new TicketActivity();

        activity.setTicket(ticket);
        activity.setPerformedBy(performedBy);
        activity.setActivityType(activityType);
        activity.setDescription(description);

        activityRepository.save(activity);
    }

    // Get activities for one ticket
    public List<TicketActivity> getTicketActivities(Long ticketId) {
        return activityRepository
                .findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // Get all activities for dashboard
    public List<TicketActivity> getAllActivities() {
        return activityRepository
                .findAllByOrderByCreatedAtDesc();
    }
}
