
package com.helpdesk.controller;

import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.service.TicketService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/agent")
public class AgentController {

    private final UserRepository userRepository;
    private final TicketService ticketService;

    public AgentController(
            UserRepository userRepository,
            TicketService ticketService) {

        this.userRepository = userRepository;
        this.ticketService = ticketService;
    }

    // Agent Dashboard
    @GetMapping("/dashboard")
    public String showDashboard(
            Authentication authentication,
            Model model) {

        User agent = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("Agent not found"));

        model.addAttribute("agent", agent);

        model.addAttribute(
                "tickets",
                ticketService.getAgentTickets(agent.getId()));

        model.addAttribute(
                "agents",
                userRepository.findByRole("AGENT"));

        return "agent-dashboard";
    }

    // Update assigned ticket status
    @PostMapping("/tickets/{id}/update-status")
    public String updateTicketStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        User agent = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("Agent not found"));

        ticketService.updateAgentTicketStatus(
                id, agent.getId(), status);

        return "redirect:/agent/dashboard";
    }
}
