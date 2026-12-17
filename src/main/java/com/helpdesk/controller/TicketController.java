
package com.helpdesk.controller;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.repository.TicketActivityRepository;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.CommentService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;
    private final CommentService commentService;
    private final TicketActivityRepository ticketActivityRepository;

    public TicketController(
            TicketService ticketService,
            UserRepository userRepository,
            CommentService commentService,
            TicketActivityRepository ticketActivityRepository) {

        this.ticketService = ticketService;
        this.userRepository = userRepository;
        this.commentService = commentService;
        this.ticketActivityRepository = ticketActivityRepository;
    }

    // Show ticket creation page
    @GetMapping("/new")
    public String showCreateTicketPage() {
        return "create-ticket";
    }

    // Save a new ticket
    @PostMapping("/create")
    public String createTicket(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam String priority,
            Authentication authentication) {

        User customer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        ticketService.createTicket(
                title, description, category, priority, customer);

        return "redirect:/tickets";
    }

    // Show customer tickets with filters
    @GetMapping
    public String showTickets(
            Authentication authentication,
            Model model,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category) {

        User customer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        model.addAttribute(
                "tickets",
                ticketService.filterCustomerTickets(
                        customer, status, priority, category));

        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedCategory", category);

        return "tickets";
    }

    // Show individual ticket details with activity timeline
    @GetMapping("/{id}")
    public String showTicketDetails(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        User customer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        Ticket ticket = ticketService.getTicketById(id);

        // Customers can view only their own tickets
        if (!ticket.getCreatedBy().getId().equals(customer.getId())) {
            return "redirect:/tickets";
        }

        model.addAttribute("ticket", ticket);

        model.addAttribute(
                "comments",
                commentService.getComments(id));

        model.addAttribute(
                "activities",
                ticketActivityRepository
                        .findByTicketIdOrderByCreatedAtAsc(id));

        return "ticket-details";
    }
}
