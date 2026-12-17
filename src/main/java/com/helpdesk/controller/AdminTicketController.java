package com.helpdesk.controller;

import com.helpdesk.repository.UserRepository;
import com.helpdesk.service.TicketService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    public AdminTicketController(
            TicketService ticketService,
            UserRepository userRepository) {
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showAllTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            Model model) {

        model.addAttribute("tickets",
                ticketService.getAllTickets().stream()
                        .filter(t -> status == null || status.isBlank()
                                || status.equals(t.getStatus()))
                        .filter(t -> priority == null || priority.isBlank()
                                || priority.equals(t.getPriority()))
                        .filter(t -> category == null || category.isBlank()
                                || category.equals(t.getCategory()))
                        .toList());

        model.addAttribute("agents", userRepository.findByRole("AGENT"));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedCategory", category);

        return "admin-tickets";
    }

    @PostMapping("/{id}/assign")
    public String assignTicket(
            @PathVariable Long id,
            @RequestParam Long agentId) {

        ticketService.assignTicket(id, agentId);
        return "redirect:/admin/tickets";
    }
}
