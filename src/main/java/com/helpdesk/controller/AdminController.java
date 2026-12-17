
package com.helpdesk.controller;

import com.helpdesk.service.RegistrationService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.SLAService;
import com.helpdesk.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final RegistrationService registrationService;
    private final TicketService ticketService;
    private final UserRepository userRepository;
    private final SLAService slaService;

    public AdminController(
            RegistrationService registrationService,
            TicketService ticketService,
            UserRepository userRepository,
            SLAService slaService) {

        this.registrationService = registrationService;
        this.ticketService = ticketService;
        this.userRepository = userRepository;
        this.slaService = slaService;
    }

    // CREATE AGENT
    @GetMapping("/create-agent")
    public String showCreateAgentPage() {
        return "create-agent";
    }

    @PostMapping("/create-agent")
    public String createAgent(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String department,
            Model model) {

        try {
            registrationService.registerAgent(
                    name, email, password, department);

            model.addAttribute(
                    "message", "Agent account created successfully!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "create-agent";
    }

    // VIEW TICKETS FOR ASSIGNMENT
    @GetMapping("/assign-tickets")
    public String showAssignTicketsPage(Model model) {

        model.addAttribute("tickets", ticketService.getAllTickets());

        model.addAttribute(
                "agents", userRepository.findByRole("AGENT"));

        return "assign-tickets";
    }

    // ASSIGN TICKET TO AGENT
    @PostMapping("/assign-ticket/{id}")
    public String assignTicket(
            @PathVariable Long id,
            @RequestParam Long agentId,
            Model model) {

        try {
            ticketService.assignTicket(id, agentId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("tickets", ticketService.getAllTickets());
            model.addAttribute(
                    "agents", userRepository.findByRole("AGENT"));
            return "assign-tickets";
        }

        return "redirect:/admin/assign-tickets";
    }

    // SLA POLICY MANAGEMENT
    @GetMapping("/sla")
    public String showSLAPage(Model model) {

        model.addAttribute("policies", slaService.getAllPolicies());

        return "sla-management";
    }

    // CREATE OR UPDATE SLA POLICY
    @PostMapping("/sla/save")
    public String saveSLAPolicy(
            @RequestParam String priority,
            @RequestParam Integer responseTime,
            @RequestParam Integer resolutionTime,
            Model model) {

        try {
            slaService.savePolicy(
                    priority, responseTime, resolutionTime);

            model.addAttribute(
                    "message", "SLA policy saved successfully!");

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("policies", slaService.getAllPolicies());

        return "sla-management";
    }

    // ACTIVATE OR DEACTIVATE SLA POLICY
    @PostMapping("/sla/{id}/status")
    public String updateSLAStatus(
            @PathVariable Long id,
            @RequestParam Boolean active) {

        slaService.updatePolicyStatus(id, active);

        return "redirect:/admin/sla";
    }
}
