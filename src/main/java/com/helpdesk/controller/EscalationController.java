
package com.helpdesk.controller;

import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.service.EscalationService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/escalations")
public class EscalationController {

    private final EscalationService escalationService;
    private final UserRepository userRepository;
   

    public EscalationController(
            EscalationService escalationService,
            UserRepository userRepository){
            

        this.escalationService = escalationService;
        this.userRepository = userRepository;
        
    }

    // Escalate a ticket
    @PostMapping("/{ticketId}")
    public String escalateTicket(
            @PathVariable Long ticketId,
            @RequestParam Long agentId,
            @RequestParam String reason,
            Authentication authentication) {

        User currentUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        escalationService.escalateTicket(
                ticketId,
                currentUser.getId(),
                agentId,
                reason
        );

        return "redirect:/agent/dashboard";
    }
}
