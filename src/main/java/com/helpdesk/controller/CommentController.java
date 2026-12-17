
package com.helpdesk.controller;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.service.CommentService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tickets")
public class CommentController {

    private final CommentService commentService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public CommentController(
            CommentService commentService,
            TicketRepository ticketRepository,
            UserRepository userRepository) {

        this.commentService = commentService;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/{id}/comments")
    public String addComment(
            @PathVariable Long id,
            @RequestParam String comment,
            Authentication authentication) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Ticket not found"));

        boolean isCustomer = ticket.getCreatedBy()
                .getId().equals(user.getId());

        boolean isAssignedAgent = ticket.getAssignedTo() != null
                && ticket.getAssignedTo().getId().equals(user.getId());

        boolean isAdmin = "ADMIN".equals(user.getRole());

        if (!isCustomer && !isAssignedAgent && !isAdmin) {
            return "redirect:/tickets";
        }

        if (comment == null || comment.isBlank()) {
            return "redirect:/tickets/" + id;
        }

        commentService.addComment(id, comment.trim(), user);

        return "redirect:/tickets/" + id;
    }
}
